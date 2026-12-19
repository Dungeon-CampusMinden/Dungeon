package feature.leveleditor.standalone;

import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.zip.CRC32;
import java.util.zip.Deflater;

/**
 * A minimal zip writer that keeps Unix permissions and symbolic links, which macOS restores when it
 * unpacks the archive. {@link java.util.zip.ZipOutputStream} can write neither.
 */
final class UnixZip implements AutoCloseable {

  private static final int REGULAR_FILE = 0100000;
  private static final int SYMBOLIC_LINK = 0120000;
  private static final int UTF8 = 0x800;
  private static final int DATA_DESCRIPTOR = 0x8;
  private static final int STORED = 0;
  private static final int DEFLATED = 8;
  // Unix in the upper byte, zip version 2.0 in the lower one.
  private static final int MADE_BY_UNIX = 0x314;
  private static final int VERSION = 20;

  private final OutputStream out;
  private final ByteArrayOutputStream central = new ByteArrayOutputStream();
  private final int time;
  private final int date;
  private long offset;
  private int entries;

  /**
   * Creates an archive.
   *
   * @param file file to write the archive to
   * @throws IOException if the file can not be written
   */
  UnixZip(Path file) throws IOException {
    out = new BufferedOutputStream(Files.newOutputStream(file), 1 << 16);
    LocalDateTime now = LocalDateTime.now();
    time = now.getHour() << 11 | now.getMinute() << 5 | now.getSecond() / 2;
    date = (now.getYear() - 1980) << 9 | now.getMonthValue() << 5 | now.getDayOfMonth();
  }

  /**
   * Adds a file, compressed.
   *
   * @param path path in the archive
   * @param data content of the file
   * @param executable whether the file gets the mode 755 instead of 644
   * @throws IOException if the archive can not be written
   */
  void file(String path, byte[] data, boolean executable) throws IOException {
    CRC32 crc = new CRC32();
    crc.update(data);
    long start = offset;
    // The checksum and sizes follow the compressed data in a descriptor.
    write(header(path, UTF8 | DATA_DESCRIPTOR, DEFLATED, 0, 0, 0));
    Deflater deflater = new Deflater(Deflater.BEST_SPEED, true);
    deflater.setInput(data);
    deflater.finish();
    byte[] buffer = new byte[1 << 16];
    long compressed = 0;
    while (!deflater.finished()) {
      int length = deflater.deflate(buffer);
      out.write(buffer, 0, length);
      compressed += length;
    }
    deflater.end();
    offset += compressed;
    ByteArrayOutputStream descriptor = new ByteArrayOutputStream();
    int32(descriptor, 0x08074b50);
    int32(descriptor, crc.getValue());
    int32(descriptor, compressed);
    int32(descriptor, data.length);
    write(descriptor.toByteArray());
    entry(
        path,
        UTF8 | DATA_DESCRIPTOR,
        DEFLATED,
        crc.getValue(),
        compressed,
        data.length,
        REGULAR_FILE | (executable ? 0755 : 0644),
        start);
  }

  /**
   * Adds a symbolic link.
   *
   * @param path path in the archive
   * @param target target of the link, stored as the content of the entry
   * @throws IOException if the archive can not be written
   */
  void link(String path, String target) throws IOException {
    byte[] data = target.getBytes(StandardCharsets.UTF_8);
    CRC32 crc = new CRC32();
    crc.update(data);
    long start = offset;
    write(header(path, UTF8, STORED, crc.getValue(), data.length, data.length));
    write(data);
    entry(
        path, UTF8, STORED, crc.getValue(), data.length, data.length, SYMBOLIC_LINK | 0755, start);
  }

  @Override
  public void close() throws IOException {
    try (out) {
      long start = offset;
      byte[] directory = central.toByteArray();
      write(directory);
      if (entries > 0xFFFF || offset > 0xFFFFFFFFL) {
        throw new IOException("The game is too large for a zip archive");
      }
      ByteArrayOutputStream end = new ByteArrayOutputStream();
      int32(end, 0x06054b50);
      int16(end, 0);
      int16(end, 0);
      int16(end, entries);
      int16(end, entries);
      int32(end, directory.length);
      int32(end, start);
      int16(end, 0);
      write(end.toByteArray());
    }
  }

  private void entry(
      String path,
      int flags,
      int method,
      long crc,
      long compressed,
      long size,
      int mode,
      long localHeader)
      throws IOException {
    if (localHeader > 0xFFFFFFFFL) throw new IOException("The game is too large for a zip archive");
    byte[] name = path.getBytes(StandardCharsets.UTF_8);
    int32(central, 0x02014b50);
    int16(central, MADE_BY_UNIX);
    int16(central, VERSION);
    int16(central, flags);
    int16(central, method);
    int16(central, time);
    int16(central, date);
    int32(central, crc);
    int32(central, compressed);
    int32(central, size);
    int16(central, name.length);
    int16(central, 0);
    int16(central, 0);
    int16(central, 0);
    int16(central, 0);
    // The upper half of the external attributes holds the Unix mode.
    int32(central, (long) mode << 16);
    int32(central, localHeader);
    central.writeBytes(name);
    entries++;
  }

  private byte[] header(String path, int flags, int method, long crc, long compressed, long size) {
    byte[] name = path.getBytes(StandardCharsets.UTF_8);
    ByteArrayOutputStream header = new ByteArrayOutputStream();
    int32(header, 0x04034b50);
    int16(header, VERSION);
    int16(header, flags);
    int16(header, method);
    int16(header, time);
    int16(header, date);
    int32(header, crc);
    int32(header, compressed);
    int32(header, size);
    int16(header, name.length);
    int16(header, 0);
    header.writeBytes(name);
    return header.toByteArray();
  }

  private void write(byte[] data) throws IOException {
    out.write(data);
    offset += data.length;
  }

  private static void int16(ByteArrayOutputStream out, int value) {
    out.write(value);
    out.write(value >>> 8);
  }

  private static void int32(ByteArrayOutputStream out, long value) {
    int16(out, (int) value);
    int16(out, (int) (value >>> 16));
  }
}

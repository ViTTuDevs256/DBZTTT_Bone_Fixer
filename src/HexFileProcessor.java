import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class HexFileProcessor {
	
	private final List<String> modificationLogs = new ArrayList<>();

    private byte[] data;
    private File loadedFile;

    private int partCount;
    private int partTableOffset;

    private final List<PartEntry> parts = new ArrayList<>();

    private int modifications = 0;

    private static final byte[][] VALID_ENDINGS = {
            {(byte)0x01, (byte)0x43, (byte)0x00, (byte)0x12},
            {(byte)0x01, (byte)0xC3, (byte)0x00, (byte)0x12},
            {(byte)0x01, (byte)0x43, (byte)0x01, (byte)0x12},
            {(byte)0x01, (byte)0xC3, (byte)0x01, (byte)0x12}
    };

    public void loadFile(File file) throws Exception {

        loadedFile = file;
        data = Files.readAllBytes(file.toPath());

        validateHeader();

        partCount = readUInt32LE(0x5C);
        partTableOffset = readUInt32LE(0x60);

        readParts();
    }

    private void validateHeader() throws Exception {

        boolean validA =
                (data[0] & 0xFF) == 0x70 &&
                (data[1] & 0xFF) == 0x4D &&
                (data[2] & 0xFF) == 0x64 &&
                (data[3] & 0xFF) == 0x6C;

        boolean validB =
                (data[0] & 0xFF) == 0x70 &&
                (data[1] & 0xFF) == 0x6D &&
                (data[2] & 0xFF) == 0x64 &&
                (data[3] & 0xFF) == 0x6C;

        if (!validA && !validB) {
            throw new Exception("Formato de archivo incorrecto.");
        }
    }

    private int readUInt32LE(int offset) {

        return ((data[offset] & 0xFF)) |
                ((data[offset + 1] & 0xFF) << 8) |
                ((data[offset + 2] & 0xFF) << 16) |
                ((data[offset + 3] & 0xFF) << 24);
    }

    private void readParts() {

        parts.clear();

        for (int i = 0; i < partCount; i++) {

            int entryOffset = partTableOffset + (i * 32);

            int partOffset = readUInt32LE(entryOffset + 4);

            parts.add(new PartEntry(partOffset));
        }
    }

    public void processParts() {

		modifications = 0;
		modificationLogs.clear();

		for (int i = 0; i < parts.size(); i++) {

			processSinglePart(parts.get(i), i);
		}
	}

    private void processSinglePart(PartEntry part, int partIndex) {

		int current = part.getOffset();

		int[] references = new int[4];
		boolean[] initialized = new boolean[4];

		while (true) {

			if (current + 16 > data.length) {
				return;
			}

			if (!hasValidEnding(current)) {
				return;
			}

			boolean lineModified = false;

			byte[] originalLine = new byte[16];

			System.arraycopy(data, current, originalLine, 0, 16);

			for (int col = 0; col < 4; col++) {

				int byteOffset = current + 8 + col;

				int value = data[byteOffset] & 0xFF;

				if (value == 0x00) {
					continue;
				}

				if (!initialized[col]) {

					references[col] = value;
					initialized[col] = true;
					continue;
				}

				if (value == references[col]) {

					data[byteOffset] = (byte)0xFF;

					modifications++;
					part.addModification();

					lineModified = true;

				} else {

					references[col] = value;
				}
			}

			if (lineModified) {

				modificationLogs.add(
						"[Parte "
								+ (partIndex + 1)
								+ "] "
								+ bytesToHex(data, current, 16)
				);
			}

			current += 16;
		}
	}

    private boolean hasValidEnding(int offset) {

        for (byte[] ending : VALID_ENDINGS) {

            boolean valid = true;

            for (int i = 0; i < 4; i++) {

                if (data[offset + 12 + i] != ending[i]) {
                    valid = false;
                    break;
                }
            }

            if (valid) {
                return true;
            }
        }

        return false;
    }
	
	private String bytesToHex(byte[] data, int offset, int length) {

		StringBuilder sb = new StringBuilder();

		for (int i = 0; i < length; i++) {

			sb.append(String.format("%02X ", data[offset + i]));
		}

		return sb.toString().trim();
	}

    public void save() throws IOException {

        createBackup();

        Files.write(loadedFile.toPath(), data);
    }

    public void saveAs(File destination) throws IOException {

        Files.write(destination.toPath(), data);
    }

    private void createBackup() throws IOException {

        File backup = new File(loadedFile.getAbsolutePath() + ".bak");

        Files.write(backup.toPath(), data);
    }

    public int getPartCount() {
        return partCount;
    }

    public int getModifications() {
        return modifications;
    }
	
	public List<String> getModificationLogs() {
    return modificationLogs;
	}

	public List<PartEntry> getParts() {
		return parts;
	}

    public String getLoadedFileName() {
        return loadedFile != null ? loadedFile.getName() : "";
    }
}
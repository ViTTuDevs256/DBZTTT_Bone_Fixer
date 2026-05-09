public class PartEntry {

    private final int offset;

    private int modifications;

    public PartEntry(int offset) {
        this.offset = offset;
    }

    public int getOffset() {
        return offset;
    }

    public int getModifications() {
        return modifications;
    }

    public void addModification() {
        modifications++;
    }
}
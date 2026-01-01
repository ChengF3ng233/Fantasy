package cn.feng.fantasy.ui.font;


/**
 * @author ChengFeng
 * @since 2026/1/1
 **/
public class StringIdentity {
    private final String text;
    private final float size;
    private final float blur;
    private final boolean bold;

    public StringIdentity(String text, float size, float blur, boolean bold) {
        this.text = text;
        this.size = size;
        this.blur = blur;
        this.bold = bold;
    }

    @Override
    public boolean equals(Object obj) {
        return (obj instanceof StringIdentity fi) && fi.text.equals(this.text) && fi.size == this.size && fi.blur == this.blur && fi.bold == this.bold;
    }

    @Override
    public int hashCode() {
        int h = text.hashCode();
        h = 31 * h + Float.floatToIntBits(size);
        h = 31 * h + Float.floatToIntBits(blur);
        h = 31 * h + (bold ? 1 : 0);
        return h;
    }
}

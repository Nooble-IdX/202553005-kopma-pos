package id.kopma.util;

import com.formdev.flatlaf.FlatLightLaf;

import java.awt.*;
import java.io.*;

import javax.swing.*;

public final class Tema {
    public static final Color TINTA = new Color(0x12372D),
            REDUP = new Color(0x516A61),
            HIJAU = new Color(0x006649),
            HUTAN = new Color(0x103E34),
            PINUS = new Color(0x205849),
            KUNING = new Color(0xFFCF59),
            MENTEGA = new Color(0xFFF2C8),
            JINGGA = new Color(0xD16D24),
            JERUK = new Color(0xFFB641),
            SELANG = new Color(0xF7F9F4),
            TEKS_PITA = new Color(0xEBFFF3),
            SEKAT = new Color(229, 255, 242, 74),
            LAPIS = new Color(2, 39, 28, 64),
            KILAU = new Color(225, 255, 209, 58),
            BENING = new Color(225, 255, 209, 0),
            KABUT = new Color(247, 252, 244, 46),
            SOROT = new Color(0xEEF9F2),
            TEKAN = new Color(0x014832),
            AKTIF = new Color(0x008259),
            MINT = new Color(0xDAF3E6),
            KERTAS = new Color(0xFFFFFF),
            LATAR = new Color(0xECF5EF),
            GARIS = new Color(0xCFDCD1),
            BINGKAI = new Color(0x86A99C),
            SALAH = new Color(0xA03120),
            STOK = new Color(0x904016),
            LEMBUT = new Color(0xE1ECE3),
            PUDAR = new Color(0x329777),
            BAYANG = new Color(10, 62, 41, 23),
            PERINGATAN = new Color(0xFFF0DB);
    public static final Font BIASA = font("Sans450"), TEBAL = font("Sans670");
    public static final Font LABEL = TEBAL.deriveFont(14f), RINGKAS = TEBAL.deriveFont(12f);

    private Tema() {}

    private static Font font(String nama) {
        try (InputStream in = Tema.class.getResourceAsStream("/" + nama + ".ttf")) {
            return Font.createFont(Font.TRUETYPE_FONT, in).deriveFont(15f);
        } catch (Exception e) {
            throw new IllegalStateException("Font aplikasi tidak terbaca.", e);
        }
    }

    public static void pasang() {
        FlatLightLaf.setup();
        UIManager.put("defaultFont", BIASA);
        for (String jenis :
                new String[] {
                    "Label",
                    "TextField",
                    "FormattedTextField",
                    "PasswordField",
                    "Spinner",
                    "ComboBox",
                    "List",
                    "CheckBox",
                    "Table",
                    "OptionPane",
                    "ToolTip"
                }) UIManager.put(jenis + ".font", BIASA);
        UIManager.put("Button.font", TEBAL);
        UIManager.put("OptionPane.messageFont", BIASA);
        UIManager.put("OptionPane.buttonFont", TEBAL);
        for (String k :
                new String[] {
                    "Label.foreground",
                    "Button.foreground",
                    "TextField.foreground",
                    "FormattedTextField.foreground",
                    "PasswordField.foreground",
                    "Spinner.foreground",
                    "Table.foreground",
                    "ComboBox.foreground",
                    "Table.selectionForeground",
                    "Table.selectionInactiveForeground"
                }) UIManager.put(k, TINTA);
        for (String k :
                new String[] {
                    "Button.background",
                    "Panel.background",
                    "Table.background",
                    "TextField.background",
                    "ComboBox.background",
                    "Viewport.background"
                }) UIManager.put(k, KERTAS);
        for (String k :
                new String[] {
                    "Component.focusColor",
                    "Component.focusedBorderColor",
                    "Button.focusedBorderColor",
                    "Component.accentColor"
                }) UIManager.put(k, AKTIF);
        UIManager.put("Button.arc", 19);
        UIManager.put("Component.arc", 19);
        UIManager.put("TextComponent.arc", 19);
        UIManager.put("Button.hoverBackground", SOROT);
        UIManager.put("Button.pressedBackground", MINT);
        UIManager.put("TextComponent.selectionBackground", MINT);
        UIManager.put("TextComponent.selectionForeground", TINTA);
        UIManager.put("ComboBox.selectionBackground", MINT);
        UIManager.put("ComboBox.selectionForeground", TINTA);
        UIManager.put("ComboBox.buttonStyle", "none");
        UIManager.put("ComboBox.buttonBackground", new Color(0, 0, 0, 0));
        UIManager.put("ComboBox.buttonFocusedBackground", new Color(0, 0, 0, 0));
        UIManager.put("ComboBox.popupBackground", KERTAS);
        UIManager.put("ComboBox.selectionInsets", new Insets(0, 4, 0, 4));
        UIManager.put("ComboBox.selectionArc", 12);
        UIManager.put("Spinner.buttonStyle", "none");
        UIManager.put("ComboBox.buttonArrowColor", PINUS);
        UIManager.put("Spinner.buttonArrowColor", PINUS);
        UIManager.put("TextField.placeholderForeground", REDUP);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.thumb", BINGKAI);
        UIManager.put("Component.focusWidth", 2);
        UIManager.put("Component.borderColor", BINGKAI);
        UIManager.put("Button.borderColor", GARIS);
        UIManager.put("TableHeader.background", LEMBUT);
        UIManager.put("TableHeader.foreground", REDUP);
        UIManager.put("TableHeader.separatorColor", LEMBUT);
        UIManager.put("TableHeader.bottomSeparatorColor", GARIS);
        UIManager.put("Table.selectionBackground", MINT);
        UIManager.put("Table.selectionInactiveBackground", MINT);
        UIManager.put("Table.gridColor", GARIS);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.cellMargins", new Insets(2, 10, 2, 10));
        UIManager.put("TextField.margin", new Insets(6, 10, 6, 10));
        UIManager.put("PasswordField.margin", new Insets(6, 10, 6, 10));
        UIManager.put("ComboBox.padding", new Insets(4, 9, 4, 3));
        UIManager.put("Spinner.padding", new Insets(4, 9, 4, 3));
        UIManager.put("PasswordField.showRevealButton", true);
        UIManager.put("Button.margin", new Insets(6, 14, 6, 18));
    }
}

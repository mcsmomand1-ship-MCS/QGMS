package qgms.ui.icons;

/**
 * The icons used in QGMS. Same names as the Ikonli FontAwesomeSolid icons,
 * so screens can use them without any extra library.
 * Icons: Font Awesome Free (fontawesome.com), license CC BY 4.0.
 */
public enum FontAwesomeSolid {
    HOME, PLUS_CIRCLE, CLIPBOARD_LIST, CLIPBOARD_CHECK, CHART_BAR, CHART_LINE,
    SIGN_OUT_ALT, USER, USER_CIRCLE, USERS, FILE_ALT, LIST_ALT, GRADUATION_CAP,
    CLOCK, COG, FILE_EXPORT, PRINT, ARROW_LEFT, CHECK_CIRCLE, CIRCLE, TIMES_CIRCLE;

    /** Image file of this icon inside qgms/ui/icons, for example "home.png". */
    String fileName() {
        return name().toLowerCase() + ".png";
    }
}

package com.stocktrading.utils;

import javafx.scene.Scene;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages dark/light theme switching across all active scenes.
 */
public class ThemeManager {

    public enum Theme { DARK, LIGHT }

    private static Theme        currentTheme = Theme.DARK;
    private static final List<Scene> scenes  = new ArrayList<>();

    private static final String DARK_CSS  = "/css/dark-theme.css";
    private static final String LIGHT_CSS = "/css/light-theme.css";
    private static final String BASE_CSS  = "/css/base.css";

    private ThemeManager() {}

    public static void register(Scene scene) {
        scenes.add(scene);
        applyTheme(scene, currentTheme);
    }

    public static void toggleTheme() {
        currentTheme = (currentTheme == Theme.DARK) ? Theme.LIGHT : Theme.DARK;
        scenes.forEach(s -> applyTheme(s, currentTheme));
    }

    public static void setTheme(Theme theme) {
        currentTheme = theme;
        scenes.forEach(s -> applyTheme(s, theme));
    }

    public static Theme getCurrentTheme() { return currentTheme; }
    public static boolean isDark()        { return currentTheme == Theme.DARK; }

    private static void applyTheme(Scene scene, Theme theme) {
        scene.getStylesheets().clear();
        String baseUrl  = ThemeManager.class.getResource(BASE_CSS)  != null
                ? ThemeManager.class.getResource(BASE_CSS).toExternalForm()  : "";
        String themeUrl = theme == Theme.DARK
                ? ThemeManager.class.getResource(DARK_CSS)  != null
                        ? ThemeManager.class.getResource(DARK_CSS).toExternalForm()  : ""
                : ThemeManager.class.getResource(LIGHT_CSS) != null
                        ? ThemeManager.class.getResource(LIGHT_CSS).toExternalForm() : "";
        if (!baseUrl.isEmpty())  scene.getStylesheets().add(baseUrl);
        if (!themeUrl.isEmpty()) scene.getStylesheets().add(themeUrl);
    }

    public static void unregister(Scene scene) {
        scenes.remove(scene);
    }
}

# OSGi Word Calculator

A small calculator made of two OSGi bundles. The user types two numbers as words, picks an operation, and gets the result as words.

- `com.gulsah.calculator.converter` registers a `NumberWordService` that converts between numbers and words in Turkish and English.
- `com.gulsah.calculator.ui` finds that service with a `ServiceTracker` and shows a Swing window with the four operations.

## Requirements

- Java 25
- Eclipse with Plug-in Development (the Eclipse IDE for RCP and RAP Developers includes it)

## Running in Eclipse

1. Import both projects: **File → Import → General → Existing Projects into Workspace**, and select this folder.
2. Open **Run → Run Configurations**. The **Calculator_Swing** configuration is stored in the UI project, so it appears automatically.
3. Click **Run**.

The configuration starts Equinox directly through `org.eclipse.core.runtime.adaptor.EclipseStarter`, with these VM arguments:

```
-Dosgi.bundles=reference:file:${workspace_loc:com.gulsah.calculator.converter}@start,reference:file:${workspace_loc:com.gulsah.calculator.ui}@start
-Dosgi.configuration.area=${workspace_loc}/.metadata/.plugins/calculator-osgi
-Dosgi.clean=true
-Declipse.ignoreApp=true
-Duser.language=tr
```

Closing the window stops the OSGi framework, so the process ends.

### Why not the OSGi Framework launch on macOS

Eclipse's **OSGi Framework** launch starts Equinox through the native `org.eclipse.equinox.launcher`. On macOS that launcher loads a Cocoa library before Swing starts. Swing then runs in embedded mode, and macOS treats the process as a background app: the window appears, but it cannot get keyboard focus. Starting the framework with `EclipseStarter` skips the native launcher, and the window behaves like a normal app.

## Language

The app starts in Turkish unless the active locale is English. To start in English, change `-Duser.language=tr` to `-Duser.language=en` in the run configuration. Any other language falls back to Turkish. The selector in the top-right corner switches the language while the app is running.

## Input

Numbers are entered as words, for example `otuz altı` or `thirty six`. Only the standard form is accepted: `yüz` is valid, `bir yüz` is not. Division is integer division, so `yedi ÷ iki` gives `üç`.

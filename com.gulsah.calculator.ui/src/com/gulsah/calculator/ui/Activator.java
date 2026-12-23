package com.gulsah.calculator.ui;

import org.osgi.framework.BundleActivator;
import org.osgi.framework.BundleContext;

import java.util.Locale;

import javax.swing.SwingUtilities;

import org.osgi.framework.ServiceReference;
import org.osgi.util.tracker.ServiceTracker;
import com.gulsah.calculator.converter.NumberWordService;


public class Activator implements BundleActivator {

    private ServiceTracker<NumberWordService, NumberWordService> tracker;
    private CalculatorWindow window;

    @Override
    public void start(BundleContext context) {
        Locale locale = Locale.getDefault().getLanguage().equals("en")
                ? Locale.ENGLISH
                : Locale.forLanguageTag("tr-TR");

        // Opens the window as soon as the converter service is available
        tracker = new ServiceTracker<>(context, NumberWordService.class, null) {
            @Override
            public NumberWordService addingService(ServiceReference<NumberWordService> reference) {
                NumberWordService converter = super.addingService(reference);

                SwingUtilities.invokeLater(() -> {
                    if (window == null) {
                        window = new CalculatorWindow(converter, locale);
                        window.addWindowListener(new java.awt.event.WindowAdapter() {
                            @Override
                            public void windowClosed(java.awt.event.WindowEvent e) {
                                new Thread(() -> {
                                    try {
                                        context.getBundle(0).stop();
                                    } catch (org.osgi.framework.BundleException ex) {
                                        ex.printStackTrace();
                                    }
                                }).start();
                            }
                        });
                        window.setVisible(true);
                    }
                });
                return converter;
            }

            @Override
            public void removedService(ServiceReference<NumberWordService> reference,
                    NumberWordService service) {
                closeWindow();
                super.removedService(reference, service);
            }
        };
        tracker.open();
    }

    @Override
    public void stop(BundleContext context) {
        tracker.close();
        closeWindow();
    }

    private void closeWindow() {
        SwingUtilities.invokeLater(() -> {
            if (window != null) {
                window.dispose();
                window = null;
            }
        });
    }
}
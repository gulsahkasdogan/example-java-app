package com.gulsah.calculator.converter;

import org.osgi.framework.BundleActivator;
import org.osgi.framework.BundleContext;

public class Activator implements BundleActivator {
    @Override
    public void start(BundleContext context) {
    	context.registerService(NumberWordService.class, new NumberWordServiceImpl(), null);
    }

    @Override
    public void stop(BundleContext context) {
    }
    
}
package com.gulsah.calculator.converter;
import java.util.Locale;

public interface NumberWordService {
	long toNumber(String word, Locale locale);
	String toWords(long number, Locale locale);
}

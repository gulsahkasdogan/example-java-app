package com.gulsah.calculator.converter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class NumberWordServiceImpl implements NumberWordService {

    private record Language(Locale locale, String zero, String minus, String hundred,
                            List<String> ones, List<String> tens, List<String> scales) {
        boolean isTurkish() {
            return locale.getLanguage().equals("tr");
        }
    }

    // first elements left blank intentionally so that the index and number holds ie index 1 maps to 1, 10, 1000 so on 
    private static final Language TURKISH = new Language(
            Locale.forLanguageTag("tr-TR"), "sıfır", "eksi", "yüz",
            List.of("", "bir", "iki", "üç", "dört", "beş", "altı", "yedi", "sekiz", "dokuz"),
            List.of("", "on", "yirmi", "otuz", "kırk", "elli", "altmış", "yetmiş", "seksen", "doksan"),
            List.of("", "bin", "milyon", "milyar", "trilyon", "katrilyon", "kentilyon"));

    private static final Language ENGLISH = new Language(
            Locale.ENGLISH, "zero", "minus", "hundred",
            List.of("", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine",
                    "ten", "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen",
                    "seventeen", "eighteen", "nineteen"),
            List.of("", "", "twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety"),
            List.of("", "thousand", "million", "billion", "trillion", "quadrillion", "quintillion"));

    private static Language language(Locale locale) {
        return locale.getLanguage().equals("en") ? ENGLISH : TURKISH;
    }

    @Override
    public String toWords(long number, Locale locale) {
        Language lang = language(locale);
        if (number == 0) {
            return lang.zero();
        }
        if (number <= Long.MIN_VALUE || number > Long.MAX_VALUE) {
            throw new ArithmeticException("Number out of range");
        }
        
        List<String> result = new ArrayList<>();
        
        if (number < 0) {
            result.add(lang.minus());
        }
        
        long rest = Math.abs(number);
        long scale = 1_000_000_000_000_000_000L;
        int scaleIndex = 6;
        
        while(rest > 0) {
        	int group = (int) (rest / scale);
        	rest = rest % scale;
        	
        	if(group > 0) {
        		if(!(lang.isTurkish() && scaleIndex == 1 && group == 1)) {
        			result.add(resolveGroup(group, lang));
        		}
        		
        		if(scaleIndex > 0) {
        			result.add(lang.scales().get(scaleIndex));
        		}
        	}
        	scale = scale / 1000;
        	scaleIndex--;
        }
        
        
        return String.join(" ", result);
    }

    // Resolves numbers from 0-999
    private String resolveGroup(int group, Language lang) {
        int hundreds = group / 100;
        int belowHundred = group % 100;

        List<String> result = new ArrayList<>();
        
        if(hundreds > 0) {
        	
        	if(!(lang.isTurkish() && hundreds == 1)) {
        		result.add(lang.ones().get(hundreds));
        	}
        	
        	result.add(lang.hundred());
        }
        
        if(belowHundred > 0 && belowHundred < lang.ones().size()) {
        	// it means the word has a direct representation in the ones list 
        	result.add(lang.ones().get(belowHundred)); // 1–9, or 1–19 in English
        	
        } else{
        	// we have to construct the part below hundred 
            int tens = (group % 100) / 10;
            int ones = (group % 100) % 10;
            if(tens > 0) {
            	result.add(lang.tens().get(tens));
            }
            if(ones > 0) {
            	result.add(lang.ones().get(ones));
            }
        }

        return String.join(" ", result);
    }

    @Override
    public long toNumber(String text, Locale locale) {
        Language lang = language(locale);
        String normalized = text
        		.toLowerCase(lang.locale())
        		.replace('-', ' ').trim()
                .replaceAll("\\s+", " ");
        
        if (!lang.isTurkish()) {
            normalized = normalized.replace(" and ", " ");
        }
        if (normalized.equals(lang.zero())) {
            return 0;
        }

        long total = 0;
        long current = 0;
        boolean negative = false;
        
        String[] words = normalized.split(" ");
        
        try {
        	
        	for(int i = 0; i < words.length; i++) {
        		String word = words[i];
        		if(word.equals(lang.minus())) {
        			negative = true;
        		} else if (word.equals(lang.hundred())) {
        			current = Math.multiplyExact(Math.max(current, 1), 100);
        		}
        		else if (!word.isEmpty() && lang.ones().contains(word)) {
        			current += lang.ones().indexOf(word);
        			
        		} else if (!word.isEmpty() && lang.tens().contains(word)) {
                  current += lang.tens().indexOf(word) * 10;
                  
        		} else if (!word.isEmpty() && lang.scales().contains(word)) {
        			// marks the end of a group between [0-999] so we can reset the current for the next group  
                  long scale = (long) Math.pow(1000, lang.scales().indexOf(word));
                  total = Math.addExact(total, Math.multiplyExact(Math.max(current, 1), scale));
                  current = 0;
              } else {
                  throw new IllegalArgumentException("Unknown word: " + word);
              }
        	}
        	
        	long value = Math.addExact(total, current);
        	if (negative) {
        		value = -value;
        	}
            // Rejects wrong word order, such as "bir on" or "two twenty"
            if (!toWords(value, locale).equals(normalized)) {
                throw new IllegalArgumentException("Not a valid number: " + text);
            }
            return value;
            
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Number out of range: " + text, e);
        }
    }
}

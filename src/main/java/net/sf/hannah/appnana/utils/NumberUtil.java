package net.sf.hannah.appnana.utils;

import java.text.NumberFormat;
import java.util.Locale;

import org.springframework.stereotype.Component;

@Component("numUtil")
public class NumberUtil {

    public String format(Number number, Locale locale) {
        return NumberFormat.getNumberInstance(locale).format(number);
    }
}

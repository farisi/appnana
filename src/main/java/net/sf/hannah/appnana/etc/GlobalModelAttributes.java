package net.sf.hannah.appnana.etc;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice
public class GlobalModelAttributes {

    /**
     * Metode ini akan menambahkan variabel 'currentUri' ke Model dari SEMUA
     * Controller sebelum rendering Thymeleaf.
     */
    @ModelAttribute("currentUri")
    public String getCurrentUri(HttpServletRequest request) {
        // Menggunakan HttpServletRequest yang diinjeksi Spring secara otomatis
        // untuk mendapatkan URI yang diminta.
        return request.getRequestURI();
    }
}

package br.com.ebac.modulo25;
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface TipoChave { String value(); }

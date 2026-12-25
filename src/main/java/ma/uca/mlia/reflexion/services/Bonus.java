package ma.uca.mlia.reflexion.services;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/** Marque les strategies qui versent un bonus (inspection d'annotations). */
@Retention(RetentionPolicy.RUNTIME)
public @interface Bonus {
    int pourcentage() default 5;
}
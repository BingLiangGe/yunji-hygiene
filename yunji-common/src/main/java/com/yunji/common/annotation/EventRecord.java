package com.yunji.common.annotation;


import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface EventRecord {
    String businessType() default "";

    String eventType() default "00";
}

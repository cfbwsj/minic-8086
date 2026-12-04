package org.compiler.util;

import lombok.val;

import java.security.InvalidParameterException;
import java.util.HashMap;
import java.util.Map;

/**
 **/
public class BeanFactory {
    private static final Map<Class,Object> singletons = new HashMap<>();

    private BeanFactory(){
        throw new InvalidParameterException();
    }

    public static void putSingleton(Class clazz,Object object){
        singletons.put(clazz,object);
    }
    public static <T> T getSingleton(Class<T> tClass){
        val o = singletons.get(tClass);
        return (T)o;
    }

}

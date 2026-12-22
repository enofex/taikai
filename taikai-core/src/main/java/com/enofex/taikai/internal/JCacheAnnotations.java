package com.enofex.taikai.internal;

/**
 * The names of the annotations of JCache (JSR-107), which the rules look for. They are names rather
 * than classes, so that JCache need not be on the classpath.
 */
public final class JCacheAnnotations {

  public static final String ANNOTATION_CACHE_RESULT = "javax.cache.annotation.CacheResult";
  public static final String ANNOTATION_CACHE_PUT = "javax.cache.annotation.CachePut";
  public static final String ANNOTATION_CACHE_REMOVE = "javax.cache.annotation.CacheRemove";
  public static final String ANNOTATION_CACHE_REMOVE_ALL = "javax.cache.annotation.CacheRemoveAll";

  private JCacheAnnotations() {
  }
}

package com.liveprompter.app.data.service;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava"
})
public final class TTSService_Factory implements Factory<TTSService> {
  private final Provider<Context> contextProvider;

  public TTSService_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public TTSService get() {
    return newInstance(contextProvider.get());
  }

  public static TTSService_Factory create(Provider<Context> contextProvider) {
    return new TTSService_Factory(contextProvider);
  }

  public static TTSService newInstance(Context context) {
    return new TTSService(context);
  }
}

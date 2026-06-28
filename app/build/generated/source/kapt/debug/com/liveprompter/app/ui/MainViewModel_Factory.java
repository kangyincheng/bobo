package com.liveprompter.app.ui;

import android.app.Application;
import com.liveprompter.app.data.service.TTSService;
import com.liveprompter.app.domain.repository.SettingsRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata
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
public final class MainViewModel_Factory implements Factory<MainViewModel> {
  private final Provider<Application> applicationProvider;

  private final Provider<SettingsRepository> settingsRepositoryProvider;

  private final Provider<TTSService> ttsServiceProvider;

  public MainViewModel_Factory(Provider<Application> applicationProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<TTSService> ttsServiceProvider) {
    this.applicationProvider = applicationProvider;
    this.settingsRepositoryProvider = settingsRepositoryProvider;
    this.ttsServiceProvider = ttsServiceProvider;
  }

  @Override
  public MainViewModel get() {
    return newInstance(applicationProvider.get(), settingsRepositoryProvider.get(), ttsServiceProvider.get());
  }

  public static MainViewModel_Factory create(Provider<Application> applicationProvider,
      Provider<SettingsRepository> settingsRepositoryProvider,
      Provider<TTSService> ttsServiceProvider) {
    return new MainViewModel_Factory(applicationProvider, settingsRepositoryProvider, ttsServiceProvider);
  }

  public static MainViewModel newInstance(Application application,
      SettingsRepository settingsRepository, TTSService ttsService) {
    return new MainViewModel(application, settingsRepository, ttsService);
  }
}

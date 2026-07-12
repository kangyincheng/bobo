package com.liveprompter.app.ui;

import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import androidx.camera.view.PreviewView;
import androidx.lifecycle.AndroidViewModel;
import com.liveprompter.app.data.service.RecordingService;
import com.liveprompter.app.data.service.TTSService;
import com.liveprompter.app.domain.model.PrompterSettings;
import com.liveprompter.app.domain.model.VoiceType;
import com.liveprompter.app.domain.repository.SettingsRepository;
import dagger.hilt.android.lifecycle.HiltViewModel;
import kotlinx.coroutines.flow.*;
import javax.inject.Inject;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0080\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u000f\n\u0002\u0010\u000e\n\u0002\b\u0003\b\u0007\u0018\u00002\u00020\u0001B\u001f\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u00a2\u0006\u0002\u0010\bJ\u000e\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u0019J\b\u0010\u001a\u001a\u0004\u0018\u00010\u000fJ\u0016\u0010\u001b\u001a\u00020\u00172\u0006\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u001e\u001a\u00020\rJ\b\u0010\u001f\u001a\u00020\u0017H\u0014J\u0006\u0010 \u001a\u00020\u0017J\u0006\u0010!\u001a\u00020\u0017J\u000e\u0010\"\u001a\u00020\u00172\u0006\u0010#\u001a\u00020$J\u000e\u0010%\u001a\u00020\u00172\u0006\u0010&\u001a\u00020\'J\u000e\u0010(\u001a\u00020\u00172\u0006\u0010)\u001a\u00020*J\u000e\u0010+\u001a\u00020\u00172\u0006\u0010#\u001a\u00020$J\u000e\u0010,\u001a\u00020\u00172\u0006\u0010-\u001a\u00020*J\u000e\u0010.\u001a\u00020\u00172\u0006\u0010)\u001a\u00020*J\u000e\u0010/\u001a\u00020\u00172\u0006\u00100\u001a\u000201J\u0006\u00102\u001a\u00020\u0017J\u0006\u00103\u001a\u00020\u0017J\u0006\u00104\u001a\u00020\u0017J\u0006\u00105\u001a\u00020\u0017J\u0006\u00106\u001a\u00020\u0017J\u0006\u00107\u001a\u00020\u0017J\u0006\u00108\u001a\u00020\u0017J\u0006\u00109\u001a\u00020\u0017J\u0006\u0010:\u001a\u00020\u0017J\u0006\u0010;\u001a\u00020\u0017J\u0006\u0010<\u001a\u00020\u0017J\u0006\u0010=\u001a\u00020\u0017J\u000e\u0010>\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u0019J\u000e\u0010?\u001a\u00020\u00172\u0006\u0010@\u001a\u00020AJ\u000e\u0010B\u001a\u00020\u00172\u0006\u0010C\u001a\u00020*R\u0014\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\nX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\u000fX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u000b0\u0013\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015\u00a8\u0006D"}, d2 = {"Lcom/liveprompter/app/ui/MainViewModel;", "Landroidx/lifecycle/AndroidViewModel;", "application", "Landroid/app/Application;", "settingsRepository", "Lcom/liveprompter/app/domain/repository/SettingsRepository;", "ttsService", "Lcom/liveprompter/app/data/service/TTSService;", "(Landroid/app/Application;Lcom/liveprompter/app/domain/repository/SettingsRepository;Lcom/liveprompter/app/data/service/TTSService;)V", "_uiState", "Lkotlinx/coroutines/flow/MutableStateFlow;", "Lcom/liveprompter/app/ui/MainUiState;", "isBound", "", "recordingService", "Lcom/liveprompter/app/data/service/RecordingService;", "serviceConnection", "Landroid/content/ServiceConnection;", "uiState", "Lkotlinx/coroutines/flow/StateFlow;", "getUiState", "()Lkotlinx/coroutines/flow/StateFlow;", "bindService", "", "context", "Landroid/content/Context;", "getRecordingService", "initializeCamera", "previewView", "Landroidx/camera/view/PreviewView;", "useFront", "onCleared", "pauseRecording", "resumeRecording", "setBackgroundColor", "color", "", "setFontSize", "size", "", "setScrollSpeed", "speed", "", "setTextColor", "setTtsPitch", "pitch", "setTtsSpeed", "setVoiceType", "voiceType", "Lcom/liveprompter/app/domain/model/VoiceType;", "startRecording", "startTts", "stopRecording", "stopScrolling", "stopTts", "switchCamera", "toggleEditText", "toggleFullscreen", "toggleRecording", "toggleScrolling", "toggleSettings", "toggleTts", "unbindService", "updateScriptText", "text", "", "updateScrollPosition", "position", "app_debug"})
@dagger.hilt.android.lifecycle.HiltViewModel
public final class MainViewModel extends androidx.lifecycle.AndroidViewModel {
    @org.jetbrains.annotations.NotNull
    private final com.liveprompter.app.domain.repository.SettingsRepository settingsRepository = null;
    @org.jetbrains.annotations.NotNull
    private final com.liveprompter.app.data.service.TTSService ttsService = null;
    @org.jetbrains.annotations.NotNull
    private final kotlinx.coroutines.flow.MutableStateFlow<com.liveprompter.app.ui.MainUiState> _uiState = null;
    @org.jetbrains.annotations.NotNull
    private final kotlinx.coroutines.flow.StateFlow<com.liveprompter.app.ui.MainUiState> uiState = null;
    @org.jetbrains.annotations.Nullable
    private com.liveprompter.app.data.service.RecordingService recordingService;
    private boolean isBound = false;
    @org.jetbrains.annotations.NotNull
    private final android.content.ServiceConnection serviceConnection = null;
    
    @javax.inject.Inject
    public MainViewModel(@org.jetbrains.annotations.NotNull
    android.app.Application application, @org.jetbrains.annotations.NotNull
    com.liveprompter.app.domain.repository.SettingsRepository settingsRepository, @org.jetbrains.annotations.NotNull
    com.liveprompter.app.data.service.TTSService ttsService) {
        super(null);
    }
    
    @org.jetbrains.annotations.NotNull
    public final kotlinx.coroutines.flow.StateFlow<com.liveprompter.app.ui.MainUiState> getUiState() {
        return null;
    }
    
    public final void bindService(@org.jetbrains.annotations.NotNull
    android.content.Context context) {
    }
    
    public final void unbindService(@org.jetbrains.annotations.NotNull
    android.content.Context context) {
    }
    
    public final void updateScriptText(@org.jetbrains.annotations.NotNull
    java.lang.String text) {
    }
    
    public final void toggleScrolling() {
    }
    
    public final void stopScrolling() {
    }
    
    public final void updateScrollPosition(float position) {
    }
    
    public final void startTts() {
    }
    
    public final void stopTts() {
    }
    
    public final void toggleTts() {
    }
    
    public final void setTtsSpeed(float speed) {
    }
    
    public final void setTtsPitch(float pitch) {
    }
    
    public final void setScrollSpeed(float speed) {
    }
    
    public final void setFontSize(int size) {
    }
    
    public final void setTextColor(long color) {
    }
    
    public final void setBackgroundColor(long color) {
    }
    
    public final void setVoiceType(@org.jetbrains.annotations.NotNull
    com.liveprompter.app.domain.model.VoiceType voiceType) {
    }
    
    public final void toggleFullscreen() {
    }
    
    public final void toggleSettings() {
    }
    
    public final void toggleEditText() {
    }
    
    public final void initializeCamera(@org.jetbrains.annotations.NotNull
    androidx.camera.view.PreviewView previewView, boolean useFront) {
    }
    
    public final void switchCamera() {
    }
    
    public final void startRecording() {
    }
    
    public final void pauseRecording() {
    }
    
    public final void resumeRecording() {
    }
    
    public final void stopRecording() {
    }
    
    public final void toggleRecording() {
    }
    
    @org.jetbrains.annotations.Nullable
    public final com.liveprompter.app.data.service.RecordingService getRecordingService() {
        return null;
    }
    
    @java.lang.Override
    protected void onCleared() {
    }
}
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

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u001d\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001Bu\u0012\b\b\u0002\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0007\u001a\u00020\u0005\u0012\b\b\u0002\u0010\b\u001a\u00020\u0005\u0012\b\b\u0002\u0010\t\u001a\u00020\u0005\u0012\b\b\u0002\u0010\n\u001a\u00020\u000b\u0012\b\b\u0002\u0010\f\u001a\u00020\r\u0012\b\b\u0002\u0010\u000e\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u000f\u001a\u00020\u0005\u0012\n\b\u0002\u0010\u0010\u001a\u0004\u0018\u00010\u0003\u00a2\u0006\u0002\u0010\u0011J\t\u0010\u001c\u001a\u00020\u0003H\u00c6\u0003J\t\u0010\u001d\u001a\u00020\u0005H\u00c6\u0003J\u000b\u0010\u001e\u001a\u0004\u0018\u00010\u0003H\u00c6\u0003J\t\u0010\u001f\u001a\u00020\u0005H\u00c6\u0003J\t\u0010 \u001a\u00020\u0005H\u00c6\u0003J\t\u0010!\u001a\u00020\u0005H\u00c6\u0003J\t\u0010\"\u001a\u00020\u0005H\u00c6\u0003J\t\u0010#\u001a\u00020\u0005H\u00c6\u0003J\t\u0010$\u001a\u00020\u000bH\u00c6\u0003J\t\u0010%\u001a\u00020\rH\u00c6\u0003J\t\u0010&\u001a\u00020\u0005H\u00c6\u0003Jy\u0010\'\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00052\b\b\u0002\u0010\u0007\u001a\u00020\u00052\b\b\u0002\u0010\b\u001a\u00020\u00052\b\b\u0002\u0010\t\u001a\u00020\u00052\b\b\u0002\u0010\n\u001a\u00020\u000b2\b\b\u0002\u0010\f\u001a\u00020\r2\b\b\u0002\u0010\u000e\u001a\u00020\u00052\b\b\u0002\u0010\u000f\u001a\u00020\u00052\n\b\u0002\u0010\u0010\u001a\u0004\u0018\u00010\u0003H\u00c6\u0001J\u0013\u0010(\u001a\u00020\u00052\b\u0010)\u001a\u0004\u0018\u00010\u0001H\u00d6\u0003J\t\u0010*\u001a\u00020+H\u00d6\u0001J\t\u0010,\u001a\u00020\u0003H\u00d6\u0001R\u0011\u0010\t\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b\t\u0010\u0012R\u0011\u0010\b\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b\b\u0010\u0012R\u0011\u0010\u0007\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\u0012R\u0011\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0004\u0010\u0012R\u0011\u0010\u0006\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0006\u0010\u0012R\u0013\u0010\u0010\u001a\u0004\u0018\u00010\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0014R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0014R\u0011\u0010\f\u001a\u00020\r\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0017R\u0011\u0010\n\u001a\u00020\u000b\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0019R\u0011\u0010\u000f\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u0012R\u0011\u0010\u000e\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u0012\u00a8\u0006-"}, d2 = {"Lcom/liveprompter/app/ui/MainUiState;", "", "scriptText", "", "isScrolling", "", "isTtsPlaying", "isRecording", "isPaused", "isFullscreen", "settings", "Lcom/liveprompter/app/domain/model/PrompterSettings;", "scrollPosition", "", "showSettings", "showEditText", "recordingUri", "(Ljava/lang/String;ZZZZZLcom/liveprompter/app/domain/model/PrompterSettings;FZZLjava/lang/String;)V", "()Z", "getRecordingUri", "()Ljava/lang/String;", "getScriptText", "getScrollPosition", "()F", "getSettings", "()Lcom/liveprompter/app/domain/model/PrompterSettings;", "getShowEditText", "getShowSettings", "component1", "component10", "component11", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "copy", "equals", "other", "hashCode", "", "toString", "app_debug"})
public final class MainUiState {
    @org.jetbrains.annotations.NotNull
    private final java.lang.String scriptText = null;
    private final boolean isScrolling = false;
    private final boolean isTtsPlaying = false;
    private final boolean isRecording = false;
    private final boolean isPaused = false;
    private final boolean isFullscreen = false;
    @org.jetbrains.annotations.NotNull
    private final com.liveprompter.app.domain.model.PrompterSettings settings = null;
    private final float scrollPosition = 0.0F;
    private final boolean showSettings = false;
    private final boolean showEditText = false;
    @org.jetbrains.annotations.Nullable
    private final java.lang.String recordingUri = null;
    
    public MainUiState(@org.jetbrains.annotations.NotNull
    java.lang.String scriptText, boolean isScrolling, boolean isTtsPlaying, boolean isRecording, boolean isPaused, boolean isFullscreen, @org.jetbrains.annotations.NotNull
    com.liveprompter.app.domain.model.PrompterSettings settings, float scrollPosition, boolean showSettings, boolean showEditText, @org.jetbrains.annotations.Nullable
    java.lang.String recordingUri) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.lang.String getScriptText() {
        return null;
    }
    
    public final boolean isScrolling() {
        return false;
    }
    
    public final boolean isTtsPlaying() {
        return false;
    }
    
    public final boolean isRecording() {
        return false;
    }
    
    public final boolean isPaused() {
        return false;
    }
    
    public final boolean isFullscreen() {
        return false;
    }
    
    @org.jetbrains.annotations.NotNull
    public final com.liveprompter.app.domain.model.PrompterSettings getSettings() {
        return null;
    }
    
    public final float getScrollPosition() {
        return 0.0F;
    }
    
    public final boolean getShowSettings() {
        return false;
    }
    
    public final boolean getShowEditText() {
        return false;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.String getRecordingUri() {
        return null;
    }
    
    public MainUiState() {
        super();
    }
    
    @org.jetbrains.annotations.NotNull
    public final java.lang.String component1() {
        return null;
    }
    
    public final boolean component10() {
        return false;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.String component11() {
        return null;
    }
    
    public final boolean component2() {
        return false;
    }
    
    public final boolean component3() {
        return false;
    }
    
    public final boolean component4() {
        return false;
    }
    
    public final boolean component5() {
        return false;
    }
    
    public final boolean component6() {
        return false;
    }
    
    @org.jetbrains.annotations.NotNull
    public final com.liveprompter.app.domain.model.PrompterSettings component7() {
        return null;
    }
    
    public final float component8() {
        return 0.0F;
    }
    
    public final boolean component9() {
        return false;
    }
    
    @org.jetbrains.annotations.NotNull
    public final com.liveprompter.app.ui.MainUiState copy(@org.jetbrains.annotations.NotNull
    java.lang.String scriptText, boolean isScrolling, boolean isTtsPlaying, boolean isRecording, boolean isPaused, boolean isFullscreen, @org.jetbrains.annotations.NotNull
    com.liveprompter.app.domain.model.PrompterSettings settings, float scrollPosition, boolean showSettings, boolean showEditText, @org.jetbrains.annotations.Nullable
    java.lang.String recordingUri) {
        return null;
    }
    
    @java.lang.Override
    public boolean equals(@org.jetbrains.annotations.Nullable
    java.lang.Object other) {
        return false;
    }
    
    @java.lang.Override
    public int hashCode() {
        return 0;
    }
    
    @java.lang.Override
    @org.jetbrains.annotations.NotNull
    public java.lang.String toString() {
        return null;
    }
}
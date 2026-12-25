package com.team10.recipes.viewmodel;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseUser;
import com.team10.recipes.data.model.User;
import com.team10.recipes.data.repository.AuthRepository;
import com.team10.recipes.data.repository.UserRepository;

public class ProfileViewModel extends ViewModel {

    private final UserRepository userRepository = new UserRepository();
    private final AuthRepository authRepository = new AuthRepository();

    private final MutableLiveData<User> user = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Boolean> saved = new MutableLiveData<>(false);

    public LiveData<User> getUser() {
        return user;
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public LiveData<String> getError() {
        return error;
    }

    public LiveData<Boolean> getSaved() {
        return saved;
    }

    public void consumeError() {
        error.setValue(null);
    }

    public void consumeSaved() {
        saved.setValue(false);
    }

    @Nullable
    public String getCurrentUid() {
        FirebaseUser fu = authRepository.getCurrentFirebaseUser();
        return fu == null ? null : fu.getUid();
    }

    public boolean isOwnProfile(@Nullable String userId) {
        String uid = getCurrentUid();
        return userId == null || (uid != null && uid.equals(userId));
    }

    // userId == null means the logged-in user's own profile
    public void loadUser(@Nullable String userId) {
        String uid = userId != null ? userId : getCurrentUid();
        if (uid == null) {
            error.setValue(AuthRepository.ERR_USER_NOT_FOUND);
            return;
        }
        loading.setValue(true);
        userRepository.getUser(uid, new UserRepository.Callback<User>() {
            @Override
            public void onSuccess(@Nullable User result) {
                loading.setValue(false);
                user.setValue(result);
            }

            @Override
            public void onError(String errorCode) {
                loading.setValue(false);
                error.setValue(errorCode);
            }
        });
    }

    public void updateProfile(String bio, String region) {
        String uid = getCurrentUid();
        if (uid == null) {
            error.setValue(AuthRepository.ERR_USER_NOT_FOUND);
            return;
        }
        String cleanBio = bio.trim().isEmpty() ? null : bio.trim();
        String cleanRegion = region.trim().isEmpty() ? null : region.trim();

        loading.setValue(true);
        userRepository.updateProfile(uid, cleanBio, cleanRegion, new UserRepository.Callback<Void>() {
            @Override
            public void onSuccess(@Nullable Void result) {
                loading.setValue(false);
                saved.setValue(true);
                loadUser(null);
            }

            @Override
            public void onError(String errorCode) {
                loading.setValue(false);
                error.setValue(errorCode);
            }
        });
    }
}
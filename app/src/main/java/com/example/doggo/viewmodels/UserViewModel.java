package com.example.doggo.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.doggo.callbacks.DataCallback;
import com.example.doggo.models.UserProfile;
import com.example.doggo.repositories.UserRepository;

public class UserViewModel extends ViewModel {

    public static final String NAV_HOME = "HOME";
    public static final String NAV_INFO = "INFO";

    private static String activeRole = UserProfile.ROLE_OWNER;

    private final MutableLiveData<UserProfile> userProfile = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isUpdating = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>("");
    private final MutableLiveData<String> navigationTarget = new MutableLiveData<>("");
    private final MutableLiveData<Boolean> profileSaved = new MutableLiveData<>(false);

    private final UserRepository repository;
    private boolean cleared = false;

    public UserViewModel() {
        repository = new UserRepository();
    }

    public LiveData<UserProfile> getUserProfile() {
        return userProfile;
    }

    public LiveData<Boolean> getIsUpdating() {
        return isUpdating;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<String> getNavigationTarget() {
        return navigationTarget;
    }

    public LiveData<Boolean> getProfileSaved() {
        return profileSaved;
    }

    public String getCurrentUid() {
        return repository.getCurrentUid();
    }

    public String getCurrentEmail() {
        return repository.getCurrentEmail();
    }

    public void checkSignedInUser() {
        String uid = repository.getCurrentUid();
        if (uid == null || Boolean.TRUE.equals(isUpdating.getValue())) {
            return;
        }
        resolveDestinationForUid(uid);
    }

    public void signIn(String email, String password) {
        if (Boolean.TRUE.equals(isUpdating.getValue())) {
            return;
        }
        if (isBlank(email) || isBlank(password)) {
            errorMessage.setValue("יש להזין אימייל וסיסמה");
            return;
        }

        errorMessage.setValue("");
        isUpdating.setValue(true);

        repository.signIn(email.trim(), password.trim(), new DataCallback<String>() {
            @Override
            public void onSuccess(String uid) {
                if (cleared) {
                    return;
                }
                resolveDestinationForUid(uid);
            }

            @Override
            public void onError(Exception e) {
                if (cleared) {
                    return;
                }
                errorMessage.setValue(e.getMessage());
                isUpdating.setValue(false);
            }
        });
    }

    public void signUp(String email, String password, String confirmPassword) {
        if (Boolean.TRUE.equals(isUpdating.getValue())) {
            return;
        }
        if (isBlank(email) || isBlank(password) || isBlank(confirmPassword)) {
            errorMessage.setValue("יש למלא את כל שדות ההרשמה");
            return;
        }
        if (password.trim().length() < 6) {
            errorMessage.setValue("הסיסמה חייבת להכיל לפחות 6 תווים");
            return;
        }
        if (!password.trim().equals(confirmPassword.trim())) {
            errorMessage.setValue("הסיסמאות אינן תואמות");
            return;
        }

        errorMessage.setValue("");
        isUpdating.setValue(true);

        repository.signUp(email.trim(), password.trim(), new DataCallback<String>() {
            @Override
            public void onSuccess(String uid) {
                if (cleared) {
                    return;
                }
                isUpdating.setValue(false);
                navigationTarget.setValue(NAV_INFO);
            }

            @Override
            public void onError(Exception e) {
                if (cleared) {
                    return;
                }
                errorMessage.setValue(e.getMessage());
                isUpdating.setValue(false);
            }
        });
    }

    private void resolveDestinationForUid(String uid) {
        isUpdating.setValue(true);
        repository.getUserProfile(uid, new DataCallback<UserProfile>() {
            @Override
            public void onSuccess(UserProfile profile) {
                if (cleared) {
                    return;
                }
                userProfile.setValue(profile);
                isUpdating.setValue(false);
                if (profile != null && !isBlank(profile.getFullName())) {
                    navigationTarget.setValue(NAV_HOME);
                } else {
                    navigationTarget.setValue(NAV_INFO);
                }
            }

            @Override
            public void onError(Exception e) {
                if (cleared) {
                    return;
                }
                errorMessage.setValue(e.getMessage());
                isUpdating.setValue(false);
            }
        });
    }

    public void loadUserProfile() {
        String uid = repository.getCurrentUid();
        if (uid == null || Boolean.TRUE.equals(isUpdating.getValue())) {
            return;
        }
        errorMessage.setValue("");
        isUpdating.setValue(true);

        repository.getUserProfile(uid, new DataCallback<UserProfile>() {
            @Override
            public void onSuccess(UserProfile profile) {
                if (cleared) {
                    return;
                }
                userProfile.setValue(profile);
                isUpdating.setValue(false);
            }

            @Override
            public void onError(Exception e) {
                if (cleared) {
                    return;
                }
                errorMessage.setValue(e.getMessage());
                isUpdating.setValue(false);
            }
        });
    }

    public void saveUserProfile(
            String fullName,
            String phone,
            String dateOfBirth,
            String generalArea,
            String role) {
        if (Boolean.TRUE.equals(isUpdating.getValue())) {
            return;
        }
        String uid = repository.getCurrentUid();
        if (uid == null) {
            errorMessage.setValue("יש להתחבר תחילה");
            return;
        }

        String validationError = validateProfileFields(
                fullName, phone, dateOfBirth, generalArea, role);
        if (validationError != null) {
            errorMessage.setValue(validationError);
            return;
        }

        UserProfile profile = new UserProfile(
                uid,
                fullName.trim(),
                phone.trim(),
                dateOfBirth.trim(),
                generalArea.trim(),
                role.trim()
        );

        errorMessage.setValue("");
        isUpdating.setValue(true);

        repository.saveUserProfile(profile, new DataCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                if (cleared) {
                    return;
                }
                userProfile.setValue(profile);
                isUpdating.setValue(false);
                profileSaved.setValue(true);
            }

            @Override
            public void onError(Exception e) {
                if (cleared) {
                    return;
                }
                errorMessage.setValue(e.getMessage());
                isUpdating.setValue(false);
            }
        });
    }

    public void signOut() {
        repository.signOut();
        userProfile.setValue(null);
        clearActiveRole();
    }

    public static String getActiveRole() {
        return UserProfile.ROLE_WALKER.equals(activeRole)
                ? UserProfile.ROLE_WALKER
                : UserProfile.ROLE_OWNER;
    }

    public static void setActiveRole(String role) {
        activeRole = UserProfile.ROLE_WALKER.equals(role)
                ? UserProfile.ROLE_WALKER
                : UserProfile.ROLE_OWNER;
    }

    public static void initActiveRole(String savedRole) {
        setActiveRole(UserProfile.ROLE_WALKER.equals(savedRole)
                ? UserProfile.ROLE_WALKER
                : UserProfile.ROLE_OWNER);
    }

    public static void clearActiveRole() {
        activeRole = UserProfile.ROLE_OWNER;
    }

    public static String validateProfileFields(
            String fullName,
            String phone,
            String dateOfBirth,
            String generalArea,
            String role) {
        if (isBlank(fullName)
                || isBlank(phone)
                || isBlank(dateOfBirth)
                || isBlank(generalArea)
                || isBlank(role)) {
            return "יש למלא את כל שדות הפרופיל";
        }
        return null;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    @Override
    protected void onCleared() {
        cleared = true;
        super.onCleared();
    }
}

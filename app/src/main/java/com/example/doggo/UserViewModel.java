package com.example.doggo;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class UserViewModel extends ViewModel {

    public static final String NAV_HOME = "HOME";
    public static final String NAV_INFO = "INFO";

    private static String activeRole = User.ROLE_OWNER;

    private final MutableLiveData<User> user = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isUpdating = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>("");
    private final MutableLiveData<String> nextScreen = new MutableLiveData<>("");
    private final MutableLiveData<Boolean> saved = new MutableLiveData<>(false);

    private final UserRepository repository;
    private boolean cleared = false;

    public UserViewModel() {
        repository = new UserRepository();
    }

    public LiveData<User> getUser() {
        return user;
    }

    public LiveData<Boolean> getIsUpdating() {
        return isUpdating;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<String> getNextScreen() {
        return nextScreen;
    }

    public LiveData<Boolean> getSaved() {
        return saved;
    }

    public String getCurrentUid() {
        return repository.getCurrentUid();
    }

    public String getCurrentEmail() {
        return repository.getCurrentEmail();
    }

    public void checkCurrentUser() {
        String uid = repository.getCurrentUid();
        if (uid == null || Boolean.TRUE.equals(isUpdating.getValue())) {
            return;
        }
        checkUserProfile(uid);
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
                checkUserProfile(uid);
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
            errorMessage.setValue("יש למלא את כל השדות");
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
                nextScreen.setValue(NAV_INFO);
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

    private void checkUserProfile(String uid) {
        isUpdating.setValue(true);
        repository.getUser(uid, new DataCallback<User>() {
            @Override
            public void onSuccess(User result) {
                if (cleared) {
                    return;
                }
                user.setValue(result);
                isUpdating.setValue(false);
                if (result != null && !isBlank(result.getName())) {
                    nextScreen.setValue(NAV_HOME);
                } else {
                    nextScreen.setValue(NAV_INFO);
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

    public void loadUser() {
        String uid = repository.getCurrentUid();
        if (uid == null || Boolean.TRUE.equals(isUpdating.getValue())) {
            return;
        }
        errorMessage.setValue("");
        isUpdating.setValue(true);

        repository.getUser(uid, new DataCallback<User>() {
            @Override
            public void onSuccess(User result) {
                if (cleared) {
                    return;
                }
                user.setValue(result);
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

    public void saveUser(String name, String phone, String birthDate, String area, String role) {
        if (Boolean.TRUE.equals(isUpdating.getValue())) {
            return;
        }
        String uid = repository.getCurrentUid();
        if (uid == null) {
            errorMessage.setValue("יש להתחבר תחילה");
            return;
        }
        String error = validateUser(name, phone, birthDate, area, role);
        if (error != null) {
            errorMessage.setValue(error);
            return;
        }

        User updated = new User(
                uid,
                name.trim(),
                phone.trim(),
                birthDate.trim(),
                area.trim(),
                role.trim()
        );

        errorMessage.setValue("");
        isUpdating.setValue(true);

        repository.saveUser(updated, new DataCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                if (cleared) {
                    return;
                }
                user.setValue(updated);
                isUpdating.setValue(false);
                saved.setValue(true);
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
        user.setValue(null);
        activeRole = User.ROLE_OWNER;
    }

    public static String getActiveRole() {
        return User.ROLE_WALKER.equals(activeRole) ? User.ROLE_WALKER : User.ROLE_OWNER;
    }

    public static void setActiveRole(String role) {
        activeRole = User.ROLE_WALKER.equals(role) ? User.ROLE_WALKER : User.ROLE_OWNER;
    }

    public static void initActiveRole(String savedRole) {
        setActiveRole(User.ROLE_WALKER.equals(savedRole) ? User.ROLE_WALKER : User.ROLE_OWNER);
    }

    public static String validateUser(String name, String phone, String birthDate, String area, String role) {
        if (isBlank(name) || isBlank(phone) || isBlank(birthDate) || isBlank(area) || isBlank(role)) {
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

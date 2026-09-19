package ru.metaculture.profile;

/*
 * Java side access:
 * - Profile.getUsername()
 * - Profile.getUid()
 * - Profile.getRole()
 * - Profile.getHwid()
 * - Profile.getSubscriptionEndDate()
 * - Profile.getAvatarUrl()
 */
public class Profile {

    public static String username = "mintsoft.xyz";
    public static int uid = 1337;
    public static Role role = Role.ADMIN;
    public static String hwid;
    public static String subscriptionEndDate = "05-02-2026";
    public static String avatarUrl = "";

    private Profile() {
    }

    public static String getUsername() {
        return username;
    }

    public static int getUid() {
        return uid;
    }

    public static Role getRole() {
        return role;
    }

    public static String getHwid() {
        return hwid;
    }

    public static String getSubscriptionEndDate() {
        return subscriptionEndDate;
    }

    public static String getAvatarUrl() {
        return avatarUrl;
    }
}

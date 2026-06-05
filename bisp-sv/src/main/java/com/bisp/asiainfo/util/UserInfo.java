package com.bisp.asiainfo.util;

import com.bisp.asiainfo.entity.Employee;

public class UserInfo {

    private static final ThreadLocal<Employee> currentUser = new ThreadLocal<>();

    public static void setCurrentUser(Employee employee) {
        currentUser.set(employee);
    }

    public static Employee getCurrentUser() {
        return currentUser.get();
    }

    public static void clearCurrentUser() {
        currentUser.remove();
    }
}

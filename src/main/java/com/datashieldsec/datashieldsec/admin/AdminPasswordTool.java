package com.datashieldsec.datashieldsec.admin;

public final class AdminPasswordTool {

    private AdminPasswordTool() {
    }

    public static void main(String[] args) {
        if (args.length != 1 || args[0].isBlank()) {
            System.out.println("Usage: AdminPasswordTool <plain-text-password>");
            return;
        }

        AdminPasswordHasher hasher = new AdminPasswordHasher();
        System.out.println(hasher.encode(args[0]));
    }
}

package Model;

public class Employee extends User {
    private String employeeCode;
    private String department;
    private String[] permissions;

    public Employee(String name, String id, String email, String phone,
                    String employeeCode, String department) {
        super(name, id, email, phone, "Employee");
        this.employeeCode = employeeCode;
        this.department = department;
        // Default permissions for new employees
        this.permissions = new String[]{"view_reservations", "assign_halls", "process_payments"};
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String[] getPermissions() {
        return permissions;
    }

    public void setPermissions(String[] permissions) {
        this.permissions = permissions;
    }

    @Override
    public String toString() {
        StringBuilder permissionsList = new StringBuilder();
        if (permissions != null) {
            for (int i = 0; i < permissions.length; i++) {
                permissionsList.append(permissions[i]);
                if (i < permissions.length - 1) {
                    permissionsList.append(", ");
                }
            }
        }

        return String.format("Employee: %s | ID: %s | Code: %s | Department: %s | Email: %s | Phone: %s | Permissions: [%s]",
                name, id, employeeCode, department, email, phone, permissionsList.toString());
    }
}
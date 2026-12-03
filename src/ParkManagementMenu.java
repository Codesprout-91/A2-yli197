import java.io.PrintStream;
import java.nio.file.Path;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Provides a keyboard-driven menu over the ParkManagementSystem API.
 *
 * <p>Every prompt uses println so the user always sees a complete instruction
 * before keyboard input is requested.</p>
 */
public class ParkManagementMenu {

    private final Scanner scanner;
    private final PrintStream output;
    private final ParkBackupService backupService;
    private ParkManagementSystem system;

    /**
     * Creates a menu for an empty management system.
     *
     * @param scanner the keyboard input source
     * @param output the user-facing prompt destination
     */
    public ParkManagementMenu(Scanner scanner, PrintStream output) {
        this(scanner, output, new ParkManagementSystem("Interactive Theme Park"));
    }

    /**
     * Creates a menu for an existing management system.
     *
     * @param scanner the keyboard input source
     * @param output the user-facing prompt destination
     * @param system the management system to operate
     */
    public ParkManagementMenu(Scanner scanner, PrintStream output,
                              ParkManagementSystem system) {
        if (scanner == null || output == null || system == null) {
            throw new IllegalArgumentException(
                    "Scanner, output and management system are required.");
        }
        this.scanner = scanner;
        this.output = output;
        this.system = system;
        this.backupService = new ParkBackupService();
    }

    /**
     * Runs the menu until the user selects exit or keyboard input ends.
     */
    public void run() {
        output.println("欢迎使用主题公园管理系统");
        output.println("本菜单支持人员与景点的增删改查、运营和备份恢复。");

        boolean running = true;
        while (running) {
            displayMenu();
            try {
                int choice = readInt("请选择操作编号：");
                running = executeChoice(choice);
            } catch (InputEndedException exception) {
                output.println("键盘输入已结束，系统退出。");
                running = false;
            } catch (IllegalArgumentException exception) {
                output.println("操作失败：" + exception.getMessage());
            }
        }
        output.println("已退出主题公园管理系统。");
    }

    private boolean executeChoice(int choice) {
        switch (choice) {
            case 0:
                return false;
            case 1:
                system.displaySystemReport();
                return true;
            case 2:
                addStaff();
                return true;
            case 3:
                addVisitor();
                return true;
            case 4:
                findPerson();
                return true;
            case 5:
                updatePerson();
                return true;
            case 6:
                deletePerson();
                return true;
            case 7:
                addAttraction();
                return true;
            case 8:
                listAttractions();
                return true;
            case 9:
                findAttraction();
                return true;
            case 10:
                updateAttraction();
                return true;
            case 11:
                deleteAttraction();
                return true;
            case 12:
                manageOperator();
                return true;
            case 13:
                queueVisitor();
                return true;
            case 14:
                runCycle();
                return true;
            case 15:
                saveSystem();
                return true;
            case 16:
                loadSystem();
                return true;
            default:
                output.println("无效编号，请输入 0 到 16。");
                return true;
        }
    }

    private void displayMenu() {
        output.println();
        output.println("========== 主菜单 ==========");
        output.println(" 1. 查看系统与人员列表");
        output.println(" 2. 新增工作人员");
        output.println(" 3. 新增游客");
        output.println(" 4. 按 ID 查询人员");
        output.println(" 5. 修改工作人员或游客");
        output.println(" 6. 删除工作人员或游客");
        output.println(" 7. 新增景点");
        output.println(" 8. 查看全部景点");
        output.println(" 9. 按 ID 查询景点");
        output.println("10. 修改景点");
        output.println("11. 删除景点");
        output.println("12. 分配或移除景点 operator");
        output.println("13. 安排游客排队");
        output.println("14. 运行一次景点 cycle");
        output.println("15. 保存完整系统");
        output.println("16. 恢复完整系统");
        output.println(" 0. 退出");
        output.println("============================");
    }

    private void addStaff() {
        output.println("--- 新增工作人员 ---");
        String id = readLine("请输入工号（只能包含数字）：");
        String name = readLine("请输入工作人员姓名：");
        int age = readInt("请输入年龄：");
        String role = readLine("请输入岗位，例如 Ride Operator：");
        system.addStaff(new Staff(id, name, age, role));
    }

    private void addVisitor() {
        output.println("--- 新增游客 ---");
        String id = readLine("请输入游客 ID（只能包含数字）：");
        String name = readLine("请输入游客姓名：");
        int age = readInt("请输入年龄：");
        String ticket = readLine("请输入票种，例如 Adult 或 Student：");
        system.addVisitor(new Visitor(id, name, age, ticket));
    }

    private void findPerson() {
        output.println("--- 查询人员 ---");
        String id = readLine("请输入要查询的人员 ID：");
        system.findPerson(id);
    }

    private void updatePerson() {
        output.println("--- 修改人员 ---");
        String type = readLine("请输入人员类型 STAFF 或 VISITOR：");
        String id = readLine("请输入人员 ID：");
        String name = readLine("请输入新的姓名：");
        int age = readInt("请输入新的年龄：");
        if ("STAFF".equalsIgnoreCase(type)) {
            String role = readLine("请输入新的岗位：");
            system.updateStaff(id, name, age, role);
        } else if ("VISITOR".equalsIgnoreCase(type)) {
            String ticket = readLine("请输入新的票种：");
            system.updateVisitor(id, name, age, ticket);
        } else {
            output.println("修改失败：人员类型必须是 STAFF 或 VISITOR。");
        }
    }

    private void deletePerson() {
        output.println("--- 删除人员 ---");
        String type = readLine("请输入人员类型 STAFF 或 VISITOR：");
        String id = readLine("请输入要删除的人员 ID：");
        if ("STAFF".equalsIgnoreCase(type)) {
            system.deleteStaff(id);
        } else if ("VISITOR".equalsIgnoreCase(type)) {
            system.deleteVisitor(id);
        } else {
            output.println("删除失败：人员类型必须是 STAFF 或 VISITOR。");
        }
    }

    private void addAttraction() {
        output.println("--- 新增景点 ---");
        String type = readLine("请输入景点类型 RIDE 或 SHOW：");
        String id = readLine("请输入景点 ID（只能包含数字）：");
        String name = readLine("请输入景点名称：");
        int batchSize = readInt("请输入每个 cycle 最多接待人数：");

        Attraction attraction;
        if ("RIDE".equalsIgnoreCase(type)) {
            attraction = new Ride(id, name, batchSize);
        } else if ("SHOW".equalsIgnoreCase(type)) {
            attraction = new Show(id, name, batchSize);
        } else {
            output.println("新增景点失败：类型必须是 RIDE 或 SHOW。");
            return;
        }
        system.addAttraction(attraction);
    }

    private void listAttractions() {
        output.println("--- 全部景点 ---");
        List<Attraction> attractions = system.getPark().getAttractions();
        if (attractions.isEmpty()) {
            output.println("当前没有已登记景点。");
            return;
        }
        for (Attraction attraction : attractions) {
            output.println(attraction);
        }
    }

    private void findAttraction() {
        output.println("--- 查询景点 ---");
        String id = readLine("请输入景点 ID：");
        system.findAttraction(id);
    }

    private void updateAttraction() {
        output.println("--- 修改景点 ---");
        String id = readLine("请输入景点 ID：");
        String name = readLine("请输入新的景点名称：");
        int batchSize = readInt("请输入新的每批人数：");
        system.updateAttraction(id, name, batchSize);
    }

    private void deleteAttraction() {
        output.println("--- 删除景点 ---");
        String id = readLine("请输入要删除的景点 ID：");
        system.deleteAttraction(id);
    }

    private void manageOperator() {
        output.println("--- 管理景点 operator ---");
        String action = readLine("请输入操作 ASSIGN 或 REMOVE：");
        String attractionId = readLine("请输入景点 ID：");
        if ("ASSIGN".equalsIgnoreCase(action)) {
            String staffId = readLine("请输入工作人员 ID：");
            system.assignOperator(attractionId, staffId);
        } else if ("REMOVE".equalsIgnoreCase(action)) {
            system.removeOperator(attractionId);
        } else {
            output.println("操作失败：必须输入 ASSIGN 或 REMOVE。");
        }
    }

    private void queueVisitor() {
        output.println("--- 安排游客排队 ---");
        String attractionId = readLine("请输入景点 ID：");
        String visitorId = readLine("请输入游客 ID：");
        system.queueVisitor(attractionId, visitorId);
    }

    private void runCycle() {
        output.println("--- 运行景点 cycle ---");
        String attractionId = readLine("请输入景点 ID：");
        system.runAttractionCycle(attractionId);
    }

    private void saveSystem() {
        output.println("--- 保存完整系统 ---");
        String pathText = readLine("请输入保存路径，直接回车使用 data/system-backup.csv：");
        Path path = pathText.isEmpty()
                ? Path.of("data", "system-backup.csv")
                : Path.of(pathText);
        backupService.saveSystem(system, path);
    }

    private void loadSystem() {
        output.println("--- 恢复完整系统 ---");
        String pathText = readLine("请输入备份路径，直接回车使用 data/system-backup.csv：");
        Path path = pathText.isEmpty()
                ? Path.of("data", "system-backup.csv")
                : Path.of(pathText);
        ParkManagementSystem restored = backupService.loadSystem(path);
        if (restored == null) {
            output.println("恢复失败，仍保留当前系统。");
            return;
        }
        system = restored;
        output.println("恢复成功，已切换到备份中的系统。");
    }

    private String readLine(String prompt) {
        output.println(prompt);
        if (!scanner.hasNextLine()) {
            throw new InputEndedException();
        }
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            String text = readLine(prompt);
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException exception) {
                output.println("输入无效：请输入完整整数。");
            }
        }
    }

    private static class InputEndedException extends NoSuchElementException {
        private static final long serialVersionUID = 1L;
    }
}

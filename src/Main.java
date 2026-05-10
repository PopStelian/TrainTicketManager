import service.ITrainTicketService;
import service.TrainTicketService;
import ui.IConsoleUI;
import ui.ConsoleUI;

public class Main {
    public static void main(String[] args) {
        ITrainTicketService service = TrainTicketService.createDefault();
        IConsoleUI ui = new ConsoleUI(service);
        ui.start();
    }
}

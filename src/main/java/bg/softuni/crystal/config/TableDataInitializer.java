package bg.softuni.crystal.config;

import bg.softuni.crystal.domain.entities.TableEntity;
import bg.softuni.crystal.repositories.TableRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class TableDataInitializer implements CommandLineRunner {

    private final TableRepository tableRepository;

    public TableDataInitializer(TableRepository tableRepository) {
        this.tableRepository = tableRepository;
    }
    @Override
    public void run(String... args) {
        if (tableRepository.count() == 0) {
            tableRepository.saveAll(List.of(
               new TableEntity().setCapacity(8),
               new TableEntity().setCapacity(8),
               new TableEntity().setCapacity(8)

            ));
        }
    }
}

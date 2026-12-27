package bg.softuni.crystal.config;

import bg.softuni.crystal.domain.entities.TableEntity;
import bg.softuni.crystal.repositories.TableRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.domain.Sort;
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
        List<TableEntity> tablesToCreate = List.of(
                new TableEntity().setName("Outdoor high table 1").setCapacity(10).setSmokingAllowed(true),
                new TableEntity().setName("Outdoor high table 2").setCapacity(10).setSmokingAllowed(true),
                new TableEntity().setName("Outdoor high table 3").setCapacity(10).setSmokingAllowed(true),
                new TableEntity().setName("Outdoor high table 4").setCapacity(10).setSmokingAllowed(true),
                new TableEntity().setName("Outdoor high table 5").setCapacity(10).setSmokingAllowed(true),
                new TableEntity().setName("Outdoor high table 6").setCapacity(10).setSmokingAllowed(true),
                new TableEntity().setName("Indoor corner table 1").setCapacity(5).setSmokingAllowed(false),
                new TableEntity().setName("Indoor corner table 2").setCapacity(5).setSmokingAllowed(false),
                new TableEntity().setName("Window-side table 1").setCapacity(15).setSmokingAllowed(false),
                new TableEntity().setName("Window-side table 2").setCapacity(15).setSmokingAllowed(false),
                new TableEntity().setName("Bar seating").setCapacity(6).setSmokingAllowed(false)
        );

        List<TableEntity> existingTables = tableRepository.findAll(Sort.by("id"));
        int nextDefinition = 0;

        for (TableEntity existingTable : existingTables) {
            if (existingTable.getName() == null && nextDefinition < tablesToCreate.size()) {
                TableEntity definition = tablesToCreate.get(nextDefinition++);

                existingTable
                        .setName(definition.getName())
                        .setCapacity(definition.getCapacity())
                        .setSmokingAllowed(definition.isSmokingAllowed());
            }
        }

        tableRepository.saveAll(existingTables);

        for (TableEntity table : tablesToCreate) {
            if (!tableRepository.existsByName(table.getName())) {
                tableRepository.save(table);
            }
        }
    }

}

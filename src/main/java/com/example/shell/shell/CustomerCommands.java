package com.example.shell.shell;

import com.example.shell.domain.Customer;
import com.example.shell.service.CustomerService;
import org.springframework.data.domain.Page;
import org.springframework.shell.component.StringInput;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;

@ShellComponent
public class CustomerCommands {

    private final CustomerService service;

    public CustomerCommands(CustomerService service) {
        this.service = service;
    }

    @ShellMethod(key = "customer:add", value = "Create a customer. Example: customer:add --first John --last Doe --email john.doe@example.com")
    public String add(
            @ShellOption("--first") String firstName,
            @ShellOption("--last") String lastName,
            @ShellOption("--email") String email
    ) {
        Customer c = service.create(firstName, lastName, email);
        return "Created customer id=" + c.getId() + " email=" + c.getEmail();
    }

    @ShellMethod(key = "customer:list", value = "List customers with paging. Example: customer:list --page 0 --size 5 --sortBy id --desc false")
    public String list(
            @ShellOption(defaultValue = "0") int page,
            @ShellOption(defaultValue = "5") int size,
            @ShellOption(defaultValue = "id") String sortBy,
            @ShellOption(defaultValue = "false") boolean desc
    ) {
        Page<Customer> p = service.list(page, size, sortBy, desc);
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Page %d/%d, total=%d%n", p.getNumber(), p.getTotalPages(), p.getTotalElements()));
        for (Customer c : p.getContent()) {
            sb.append(String.format(" - id=%d | %s %s | %s%n", c.getId(), c.getFirstName(), c.getLastName(), c.getEmail()));
        }
        return sb.toString();
    }

    @ShellMethod(key = "customer:get", value = "Find customer by email. Example: customer:get --email john.doe@example.com")
    public String get(@ShellOption("--email") String email) {
        Customer c = service.getByEmail(email);
        return String.format("id=%d | %s %s | %s", c.getId(), c.getFirstName(), c.getLastName(), c.getEmail());
    }

    @ShellMethod(key = "customer:update-email", value = "Update customer's email by id. Example: customer:update-email --id 1 --email new@mail.com")
    public String updateEmail(@ShellOption("--id") Long id,
                              @ShellOption("--email") String newEmail) {
        Customer c = service.updateEmail(id, newEmail);
        return "Updated id=" + c.getId() + " email=" + c.getEmail();
    }

    @ShellMethod(key = "customer:delete", value = "Delete a customer by id. Example: customer:delete --id 1")
    public String delete(@ShellOption("--id") Long id) {
        service.delete(id);
        return "Deleted id=" + id;
    }

    @ShellMethod(key = "customer:search", value = "Search by last name (contains, case-insensitive). Example: customer:search --q do --page 0 --size 5")
    public String search(@ShellOption("--q") String query,
                         @ShellOption(defaultValue = "0") int page,
                         @ShellOption(defaultValue = "5") int size) {
        Page<Customer> p = service.searchByLastName(query, page, size);
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Search '%s' -> Page %d/%d, total=%d%n", query, p.getNumber(), p.getTotalPages(), p.getTotalElements()));
        p.forEach(c ->
                sb.append(String.format(" - id=%d | %s %s | %s%n", c.getId(), c.getFirstName(), c.getLastName(), c.getEmail()))
        );
        return sb.toString();
    }
}

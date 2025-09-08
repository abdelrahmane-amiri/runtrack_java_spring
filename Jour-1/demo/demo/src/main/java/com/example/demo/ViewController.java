package com.example.demo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ViewController {
    
    @Autowired
    private PersonService personService;

    @GetMapping("/view")
    public String viewPage(Model model) {
        model.addAttribute("items", Arrays.asList("Pomme", "Banane", "Orange", "Mangue"));
        model.addAttribute("errors", new ArrayList<String>());

        model.addAttribute("savedPersons", personService.getAllPersons());
        model.addAttribute("totalPersons", personService.countPersons());

        return "view";
    }

    @PostMapping("/submit")
    public String handleForm(@RequestParam("name") String name,
                             @RequestParam("age") String ageStr,
                             Model model) {

        List<String> errors = new ArrayList<>();
        model.addAttribute("items", Arrays.asList("Pomme", "Banane", "Orange", "Mangue"));
        model.addAttribute("errors", errors);

        // Validation manuelle
        if (name == null || name.trim().isEmpty()) {
            errors.add("Le nom est obligatoire");
        }

        Integer age = null;
        if (ageStr == null || ageStr.trim().isEmpty()) {
            errors.add("L'âge est obligatoire");
        } else {
            try {
                age = Integer.parseInt(ageStr);
                if (age <= 0) {
                    errors.add("L'âge doit être supérieur à 0");
                }
            } catch (NumberFormatException e) {
                errors.add("L'âge doit être un nombre valide");
            }
        }

        if (!errors.isEmpty()) {
            model.addAttribute("savedPersons", personService.getAllPersons());
            model.addAttribute("totalPersons", personService.countPersons());
            return "view";
        }

        Person savedPerson = personService.savePerson(name, age);
        model.addAttribute("message", "✅ Bienvenue, " + name + " ! Personne sauvegardée avec l'ID : " + savedPerson.getId());

        model.addAttribute("savedPersons", personService.getAllPersons());
        model.addAttribute("totalPersons", personService.countPersons());

        return "view";
    }

    @PostMapping("/delete/{id}")
    public String deletePerson(@PathVariable Long id, Model model) {
        if (personService.deletePerson(id)) {
            model.addAttribute("message", "🗑️ Personne supprimée avec succès !");
        } else {
            model.addAttribute("message", "❌ Personne avec ID " + id + " non trouvée.");
        }
        return "redirect:/view";
    }

    @GetMapping("/edit/{id}")
    public String editPersonForm(@PathVariable Long id, Model model) {
        Optional<Person> person = personService.getPersonById(id);

        if (person.isPresent()) {
            model.addAttribute("items", Arrays.asList("Pomme", "Banane", "Orange", "Mangue"));
            model.addAttribute("errors", new ArrayList<String>());
            model.addAttribute("editPerson", person.get());
            model.addAttribute("isEditing", true);

            model.addAttribute("savedPersons", personService.getAllPersons());
            model.addAttribute("totalPersons", personService.countPersons());

            return "view"; // On reste sur la même page view.html
        } else {
            model.addAttribute("message", "❌ Personne avec ID " + id + " non trouvée.");
            return "redirect:/view";
        }
    }

    @PostMapping("/update")
    public String updatePerson(@RequestParam("id") Long id,
                               @RequestParam("name") String name,
                               @RequestParam("age") String ageStr,
                               Model model) {

        List<String> errors = new ArrayList<>();
        Integer age = null;

        if (name == null || name.trim().isEmpty()) {
            errors.add("Le nom est obligatoire");
        }

        if (ageStr == null || ageStr.trim().isEmpty()) {
            errors.add("L'âge est obligatoire");
        } else {
            try {
                age = Integer.parseInt(ageStr);
                if (age <= 0) {
                    errors.add("L'âge doit être supérieur à 0");
                }
            } catch (NumberFormatException e) {
                errors.add("L'âge doit être un nombre valide");
            }
        }

        if (!errors.isEmpty()) {
            Optional<Person> originalPerson = personService.getPersonById(id);
            if (originalPerson.isPresent()) {
                Person person = originalPerson.get();
                person.setFirstName(name);
                person.setAge(age);
                model.addAttribute("editPerson", person);
                model.addAttribute("errors", errors);
                model.addAttribute("isEditing", true);

                model.addAttribute("items", Arrays.asList("Pomme", "Banane", "Orange", "Mangue"));
                model.addAttribute("savedPersons", personService.getAllPersons());
                model.addAttribute("totalPersons", personService.countPersons());

                return "view";
            }
        }

        Optional<Person> updatedPerson = personService.updatePerson(id, name, age);
        if (updatedPerson.isPresent()) {
            model.addAttribute("message", "✏️ Personne '" + name + "' mise à jour avec succès !");
        } else {
            model.addAttribute("message", "❌ Personne avec ID " + id + " non trouvée.");
        }

        return "redirect:/view";
    }
}

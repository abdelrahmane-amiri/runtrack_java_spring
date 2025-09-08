package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class PersonService {

    @Autowired
    private PersonRepository personRepository;

    // Récupérer toutes les personnes
    public List<Person> getAllPersons() {
        return personRepository.findAll();
    }

    // Récupérer une personne par ID
    public Optional<Person> getPersonById(Long id) {
        return personRepository.findById(id);
    }

    // Sauvegarder une nouvelle personne
    public Person savePerson(String firstName, Integer age) {
        Person newPerson = new Person(firstName, age);
        return personRepository.save(newPerson);
    }

    // Mettre à jour une personne existante
    public Optional<Person> updatePerson(Long id, String firstName, Integer age) {
        return personRepository.findById(id).map(person -> {
            person.setFirstName(firstName);
            person.setAge(age);
            return personRepository.save(person);
        });
    }

    // Supprimer une personne par ID
    public boolean deletePerson(Long id) {
        if (personRepository.existsById(id)) {
            personRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // Compter le nombre de personnes
    public long countPersons() {
        return personRepository.count();
    }
}

package com.autiguide.autiguide.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;


@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Table(name = "utilisateurs")
@Data               // Lombok : génère automatiquement getters, setters, toString, equals
@NoArgsConstructor  // Lombok : génère un constructeur sans arguments
@AllArgsConstructor // Lombok : génère un constructeur avec tous les arguments
public abstract class Utilisateur {

    // Clé primaire auto-incrémentée
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nom de famille de l'utilisateur
    private String nom;

    // Prénom de l'utilisateur
    private String prenom;

    // Email unique - utilisé pour la connexion
    @Column(unique = true, nullable = false)
    private String email;

    // Mot de passe (sera chiffré avec BCrypt dans le service)
    @Column(nullable = false)
    private String motDePasse;

    // Date d'inscription automatiquement enregistrée
    private LocalDate dateInscription;
}
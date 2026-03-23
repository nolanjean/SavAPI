package org.ldv.savonapi.service
import org.ldv.savonapi.model.dao.*
import org.ldv.savonapi.model.entity.*
import org.ldv.savonapi.model.id.LigneIngredientId
import org.ldv.savonapi.model.id.ResultatId
import org.springframework.boot.CommandLineRunner
import org.springframework.core.env.Environment
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
@Component
class DataInitializer(
    private val ingredientDAO: IngredientDAO,
    private val caracteristiqueDAO: CaracteristiqueDAO,
    private val mentionDAO: MentionDAO,
    private val recetteDAO: RecetteDAO,
    private val resultatDAO: ResultatDAO,
    private val roleDAO: RoleDAO,
    private val utilisateurDAO: UtilisateurDAO,
    private val passwordEncoder: PasswordEncoder,
    private val ligneIngredientDAO: LigneIngredientDAO,
    private val env: Environment // Injecté pour vérifier le profil actif
) : CommandLineRunner {
    @Transactional
    override fun run(vararg args: String?) {
        // 1. Données de base (Toujours exécuté)
        initIngredients()
        initCaracteristiques()
        initMentions()
        initRecettes()
        initRoles()
        // 2. Données spécifiques au développement
        if (env.activeProfiles.contains("dev")) {
            initDevUsers()
        }
    }
    private fun initIngredients() {
        if (ingredientDAO.count() == 0L) {
            val coco = Ingredient(id = 1, nom = "Coco", iode = 9f, ins = 248f,
                sapo = 257f, volMousse = 13.326f, tenueMousse = 9.560f, lavant = 14.462f, douceur
                = 7.746f, durete = 9.390f, solubilite = 11.204f, sechage = 11.880f, estCorpsGras =
                    true)
            val olive = Ingredient(id = 2, nom = "Olive", iode = 78f, ins = 111f,
                sapo = 189f, lavant = 10.192f, volMousse = 9.838f, tenueMousse = 9.152f, douceur =
                    9.260f, durete = 10.144f, solubilite = 9.298f, sechage = 10.194f, estCorpsGras =
                    true)
            ingredientDAO.saveAll(listOf(coco, olive))
        }
    }
    private fun initCaracteristiques() {
        if (caracteristiqueDAO.count() == 0L) {
            val noms = listOf("Iode", "Indice INS", "Douceur", "Lavant", "Volume de mousse", "Tenue de mousse", "Dureté", "Solubilité", "Séchage")
            val liste = noms.mapIndexed { index, nom -> Caracteristique(id =
                (index + 1).toLong(), nom = nom) }
            caracteristiqueDAO.saveAll(liste)
        }
    }
    private fun initMentions() {
        if (mentionDAO.count() == 0L) {
            val caracteristiques = caracteristiqueDAO.findAll()
            val mentions = mutableListOf<Mention>()
            caracteristiques.forEach { c ->
                when (c.nom) {
                    "Iode" -> {
                        mentions.add(Mention(label = "Très faible", noteMin = 0f,
                            noteMax = 30f, caracteristique = c))
                        mentions.add(Mention(label = "Faible", noteMin = 30f,
                            noteMax = 70f, caracteristique = c))
                        mentions.add(Mention(label = "Élevé", noteMin = 70f,
                            noteMax = 100f, caracteristique = c))
                    }
                    "Indice INS" -> {
                        mentions.add(Mention(label = "Faible", noteMin = 0f,
                            noteMax = 100f, caracteristique = c))
                        mentions.add(Mention(label = "Optimal", noteMin = 100f,
                            noteMax = 160f, caracteristique = c))
                        mentions.add(Mention(label = "Trop élevé", noteMin = 160f,
                            noteMax = 200f, caracteristique = c))
                    }
                    "Douceur" -> {
                        mentions.add(Mention(label = "Insuffisante", noteMin = 0f,
                            noteMax = 5f, caracteristique = c))
                        mentions.add(Mention(label = "Bonne", noteMin = 5f,
                            noteMax = 10f, caracteristique = c))
                    }
                    "Lavant" -> {
                        mentions.add(Mention(label = "Faible", noteMin = 0f,
                            noteMax = 7f, caracteristique = c))
                        mentions.add(Mention(label = "Excellent", noteMin = 7f,
                            noteMax = 15f, caracteristique = c))
                    }
                    "Volume de mousse" -> {
                        mentions.add(Mention(label = "Faible", noteMin = 0f,
                            noteMax = 8f, caracteristique = c))
                        mentions.add(Mention(label = "Optimal", noteMin = 8f,
                            noteMax = 15f, caracteristique = c))
                    }
                    "Tenue de mousse" -> {
                        mentions.add(Mention(label = "Peu stable", noteMin = 0f,
                            noteMax = 5f, caracteristique = c))
                        mentions.add(Mention(label = "Stable", noteMin = 5f,
                            noteMax = 10f, caracteristique = c))
                    }
                    "Dureté" -> {
                        mentions.add(Mention(label = "Mou", noteMin = 0f, noteMax
                        = 5f, caracteristique = c))
                        mentions.add(Mention(label = "Dur", noteMin = 5f, noteMax
                        = 10f, caracteristique = c))
                    }
                    "Solubilité" -> {
                        mentions.add(Mention(label = "Faible", noteMin = 0f,
                            noteMax = 5f, caracteristique = c))
                        mentions.add(Mention(label = "Moyenne", noteMin = 5f,
                            noteMax = 10f, caracteristique = c))
                        mentions.add(Mention(label = "Forte", noteMin = 10f,
                            noteMax = 15f, caracteristique = c))
                    }
                    "Séchage" -> {
                        mentions.add(Mention(label = "Lent", noteMin = 0f, noteMax
                        = 5f, caracteristique = c))
                        mentions.add(Mention(label = "Moyen", noteMin = 5f,
                            noteMax = 10f, caracteristique = c))
                        mentions.add(Mention(label = "Rapide", noteMin = 10f,
                            noteMax = 15f, caracteristique = c))
                    }
                }
            }
            mentionDAO.saveAll(mentions)
        }
    }
    private fun initRecettes() {
        if (recetteDAO.count() == 0L) {
            val coco = ingredientDAO.findById(1).orElseThrow()
            val olive = ingredientDAO.findById(2).orElseThrow()
            val r1 = Recette(titre = "Savon Hydratant", description = "Doux",
                surgraissage = 0f, avecSoude = true, concentrationAlcalin = 30f, apportEnEau =
                    371.66f, qteAlcalin = 530.95f)
            val r2 = Recette(titre = "Savon Hydratant Reduction 2", description =
                "Doux", surgraissage = 5f, avecSoude = true, concentrationAlcalin = 30f,
                apportEnEau = 380f, qteAlcalin = 542.85f)
            recetteDAO.saveAll(listOf(r1, r2))
            val lignes = listOf(
                LigneIngredient(quantite = 500f, pourcentage = 50f, ingredient =
                    coco, recette = r1, ligneIngredientId = LigneIngredientId(1L, r1.id!!)),
                LigneIngredient(quantite = 500f, pourcentage = 50f, ingredient =
                    olive, recette = r1, ligneIngredientId = LigneIngredientId(2L, r1.id!!)),
                LigneIngredient(quantite = 250f, pourcentage = 25f, ingredient =
                    olive, recette = r2, ligneIngredientId = LigneIngredientId(2L, r2.id!!)),
                LigneIngredient(quantite = 750f, pourcentage = 75f, ingredient =
                    coco, recette = r2, ligneIngredientId = LigneIngredientId(1L, r2.id!!))
            )
            ligneIngredientDAO.saveAll(lignes)
            // Initialisation simplifiée des résultats pour l'exemple
            val resultats = mutableListOf<Resultat>()
            for (i in 1..9) {
                val carac = caracteristiqueDAO.findById(i.toLong()).orElseThrow()
                resultats.add(Resultat(ResultatId(i.toLong(), r1.id!!), 10f, r1,
                    carac, null))
                resultats.add(Resultat(ResultatId(i.toLong(), r2.id!!), 10f, r2,
                    carac, null))
            }
            resultatDAO.saveAll(resultats)
        }
    }
    private fun initRoles() {
        if (roleDAO.count() == 0L) {
            val roleAdmin = Role(id = 1, nom = "admin", nomLogic = "ROLE_ADMIN")
            val roleUser = Role(id = 2, nom = "utilisateur", nomLogic =
                "ROLE_UTILISATEUR")
            roleDAO.saveAll(listOf(roleAdmin, roleUser))
        }
    }
    private fun initDevUsers() {
        if (utilisateurDAO.count() == 0L) {
            val roleAdmin = roleDAO.findById(1L).get()
            val roleUser = roleDAO.findById(2L).get()
            val admin = Utilisateur(username = "Nimda", email = "admin@email.com",
                password = passwordEncoder.encode("admin@email.com1"), role = roleAdmin)
            val user = Utilisateur(username = "Ruetasilitu", email =
                "utilisateur@email.com", password =
                passwordEncoder.encode("utilisateur@email.com1"), role = roleUser)
            val adm = Utilisateur(username = "adm", email = "adm@email.com",
                password = passwordEncoder.encode("123"), role = roleAdmin)
            utilisateurDAO.saveAll(listOf(admin, user, adm))
            // Attacher les recettes existantes à l'utilisateur de dev
            val recettes = recetteDAO.findAll()
            recettes.forEach { it.utilisateur = user }
            recetteDAO.saveAll(recettes)
        }
    }
}
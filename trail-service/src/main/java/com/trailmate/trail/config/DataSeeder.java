package com.trailmate.trail.config;

import com.trailmate.trail.entity.Trail;
import com.trailmate.trail.repository.TrailRepository;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@AllArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataSeeder.class);

    private final TrailRepository trailRepository;

    @Override
    public void run(String... args) {
        if (trailRepository.count() > 0) {
            logger.info("Database already contains trails, skipping seed");
            return;
        }

        List<Trail> trails = List.of(
                Trail.builder()
                        .name("Varful Omu")
                        .region("Bucegi")
                        .difficulty("Hard")
                        .lengthKm(14.0)
                        .estimatedDuration("6-7 hours")
                        .bestSeason("June - September")
                        .description("The highest peak in the Bucegi Mountains at 2,505m. A challenging trail with stunning panoramic views of the surrounding Carpathian ranges. The route passes through alpine meadows and rocky terrain.")
                        .build(),

                Trail.builder()
                        .name("Crucea de pe Caraiman")
                        .region("Bucegi")
                        .difficulty("Medium")
                        .lengthKm(10.0)
                        .estimatedDuration("4-5 hours")
                        .bestSeason("May - October")
                        .description("Trail leading to the Heroes Cross on Caraiman Peak at 2,291m. The cross is one of the tallest in the world and was built to honor heroes of World War I. Offers spectacular views over the Prahova Valley.")
                        .build(),

                Trail.builder()
                        .name("Traseul Jepilor")
                        .region("Bucegi")
                        .difficulty("Medium")
                        .lengthKm(8.0)
                        .estimatedDuration("3-4 hours")
                        .bestSeason("May - October")
                        .description("A scenic trail through dense juniper bushes in the Bucegi plateau. The path winds through unique rock formations shaped by wind and rain over thousands of years.")
                        .build(),

                Trail.builder()
                        .name("Creasta Piatra Craiului")
                        .region("Piatra Craiului")
                        .difficulty("Hard")
                        .lengthKm(18.0)
                        .estimatedDuration("10-12 hours")
                        .bestSeason("July - September")
                        .description("The main ridge traverse of Piatra Craiului, one of the most spectacular and demanding trails in Romania. The narrow limestone ridge offers breathtaking views but requires experience and good weather conditions.")
                        .build(),

                Trail.builder()
                        .name("La Stana")
                        .region("Piatra Craiului")
                        .difficulty("Easy")
                        .lengthKm(4.0)
                        .estimatedDuration("2 hours")
                        .bestSeason("April - November")
                        .description("A gentle walk to a traditional shepherd's hut in the Piatra Craiului National Park. Perfect for families, the trail passes through wildflower meadows with views of the main ridge.")
                        .build(),

                Trail.builder()
                        .name("Varful Moldoveanu")
                        .region("Fagaras")
                        .difficulty("Hard")
                        .lengthKm(22.0)
                        .estimatedDuration("10-12 hours")
                        .bestSeason("June - September")
                        .description("Romania's highest peak at 2,544m. The trail from Cabana Podragu follows the main Fagaras ridge with exposed sections. Requires good fitness and early start due to length.")
                        .build(),

                Trail.builder()
                        .name("Lacul Balea")
                        .region("Fagaras")
                        .difficulty("Medium")
                        .lengthKm(6.0)
                        .estimatedDuration("3 hours")
                        .bestSeason("June - October")
                        .description("A popular trail to the glacial Balea Lake at 2,034m in the Fagaras Mountains. The lake is surrounded by steep rocky walls and is accessible from the Transfagarasan road.")
                        .build(),

                Trail.builder()
                        .name("Cascada Balea")
                        .region("Fagaras")
                        .difficulty("Easy")
                        .lengthKm(3.0)
                        .estimatedDuration("1.5 hours")
                        .bestSeason("May - October")
                        .description("Short trail to the beautiful Balea Waterfall, which cascades down from a height of about 60 meters. An easy walk suitable for all ages with a rewarding endpoint.")
                        .build(),

                Trail.builder()
                        .name("Varful Negoiu")
                        .region("Fagaras")
                        .difficulty("Hard")
                        .lengthKm(20.0)
                        .estimatedDuration("9-10 hours")
                        .bestSeason("June - September")
                        .description("Romania's second highest peak at 2,535m. A demanding ridge trail with stunning views. The approach from the north involves steep scree slopes and requires mountaineering experience.")
                        .build(),

                Trail.builder()
                        .name("Sapte Scari")
                        .region("Brasov")
                        .difficulty("Easy")
                        .lengthKm(3.0)
                        .estimatedDuration("1.5 hours")
                        .bestSeason("April - November")
                        .description("The Seven Ladders Canyon near Brasov features a series of waterfalls connected by metal ladders. A unique and exciting experience suitable for families and beginners.")
                        .build(),

                Trail.builder()
                        .name("Varful Postavaru")
                        .region("Brasov")
                        .difficulty("Medium")
                        .lengthKm(8.0)
                        .estimatedDuration("3-4 hours")
                        .bestSeason("Year-round")
                        .description("The main peak above Poiana Brasov ski resort at 1,799m. Multiple routes lead to the summit where a mountain hut serves traditional food. Panoramic views of Brasov and the surrounding mountains.")
                        .build(),

                Trail.builder()
                        .name("Cheile Rasnoavei")
                        .region("Brasov")
                        .difficulty("Easy")
                        .lengthKm(5.0)
                        .estimatedDuration("2 hours")
                        .bestSeason("April - November")
                        .description("A gentle gorge trail near Rasnov featuring limestone walls and a peaceful forest path. The trail follows a stream through the narrow canyon and is perfect for a relaxing half-day outing.")
                        .build(),

                Trail.builder()
                        .name("Lacul Sfanta Ana")
                        .region("Harghita")
                        .difficulty("Easy")
                        .lengthKm(2.0)
                        .estimatedDuration("1 hour")
                        .bestSeason("May - October")
                        .description("A short walk to Romania's only volcanic crater lake. The perfectly round lake sits in the crater of the Ciomatu Mare volcano surrounded by dense forest. A unique geological site in Eastern Europe.")
                        .build(),

                Trail.builder()
                        .name("Cheile Bicazului")
                        .region("Neamt")
                        .difficulty("Medium")
                        .lengthKm(7.0)
                        .estimatedDuration("3 hours")
                        .bestSeason("May - October")
                        .description("A spectacular gorge carved by the Bicaz River through limestone mountains. The trail follows the road through the narrowest section where cliffs rise 300m on both sides. Connects to Lacul Rosu (Red Lake).")
                        .build(),

                Trail.builder()
                        .name("Varful Toaca")
                        .region("Ceahlau")
                        .difficulty("Medium")
                        .lengthKm(12.0)
                        .estimatedDuration("5-6 hours")
                        .bestSeason("May - October")
                        .description("The main peak of the Ceahlau Massif at 1,904m, known as the Holy Mountain of Romania. The trail from Izvorul Muntelui passes through ancient forests and features unique rock formations including the famous Dochia stones.")
                        .build()
        );

        trailRepository.saveAll(trails);
        logger.info("Seeded {} Romanian hiking trails", trails.size());
    }
}

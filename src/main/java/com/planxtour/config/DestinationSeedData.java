package com.planxtour.config;

import java.util.List;

/**
 * Complete local seed catalog for all 28 Indian States and 8 Union Territories (36 regions).
 * Each region includes 2-3 famous destinations with accurate coordinates, budget estimates,
 * and 2-3 attractions per destination for offline itinerary generation and Leaflet mapping.
 */
public final class DestinationSeedData {

    private DestinationSeedData() {}

    public record AttrSeed(
        String name,
        String category,
        String description,
        double lat,
        double lng,
        double entryFee,
        double durationHours,
        String slot
    ) {}

    public record DestSeed(
        String name,
        String stateOrUt,
        String regionType,
        String city,
        String category,
        String description,
        double lat,
        double lng,
        String bestSeason,
        double accommodation,
        double food,
        double transport,
        double sightseeing,
        List<AttrSeed> attractions
    ) {
        public double totalDaily() { return accommodation + food + transport + sightseeing; }
        public String imageUrl() {
            return switch (category.toUpperCase()) {
                case "HERITAGE" -> "/images/heritage.jpg";
                case "BEACH" -> "/images/beach.jpg";
                case "MOUNTAIN", "ADVENTURE" -> "/images/mountains.jpg";
                case "SPIRITUAL" -> "/images/spiritual.jpg";
                case "WILDLIFE" -> "/images/wildlife.jpg";
                default -> "/images/nature.jpg";
            };
        }
    }

    public static List<DestSeed> allDestinations() {
        return List.of(
            // 1. Andhra Pradesh (STATE)
            new DestSeed("Visakhapatnam", "Andhra Pradesh", "STATE", "Visakhapatnam", "BEACH",
                "Coastal port city framed by the Eastern Ghats and Bay of Bengal beaches, known for maritime museums and scenic drives.",
                17.6868, 83.2185, "Oct - Mar", 1600, 650, 500, 250, List.of(
                    new AttrSeed("RK Beach & Submarine Museum", "Beach", "Scenic seafront promenade with a decommissioned Indian Navy submarine museum.", 17.7143, 83.3237, 70, 2.5, "EVENING"),
                    new AttrSeed("Kailasagiri Hilltop Park", "Nature", "Panoramic hilltop park overlooking the coastline with ropeway access.", 17.7492, 83.3422, 100, 2.0, "AFTERNOON"),
                    new AttrSeed("Yarada Beach", "Beach", "Quiet crescent bay framed by green hills south of the port.", 17.6540, 83.2683, 0, 2.5, "MORNING")
                )),
            new DestSeed("Tirupati", "Andhra Pradesh", "STATE", "Tirupati", "SPIRITUAL",
                "Major pilgrimage hub nestled at the foothills of the Seshachalam Hills, famous for ancient Dravidian temple architecture.",
                13.6288, 79.4192, "Sep - Feb", 1200, 500, 400, 200, List.of(
                    new AttrSeed("Sri Venkateswara Temple", "Spiritual", "Iconic hilltop temple in Tirumala drawing millions of pilgrims annually.", 13.6833, 79.3474, 0, 4.0, "MORNING"),
                    new AttrSeed("Silathoranam Natural Arch", "Nature", "Rare geological rock arch near the Tirumala hills.", 13.6866, 79.3389, 0, 1.0, "AFTERNOON"),
                    new AttrSeed("Sri Padmavathi Ammavari Temple", "Spiritual", "Historic temple complex in Tiruchanur dedicated to Goddess Padmavathi.", 13.6063, 79.4501, 0, 1.5, "EVENING")
                )),
            new DestSeed("Araku Valley", "Andhra Pradesh", "STATE", "Araku", "NATURE",
                "Misty Eastern Ghats hill station celebrated for organic coffee plantations, limestone caves, and tribal heritage.",
                18.3273, 82.8775, "Oct - Feb", 1400, 550, 600, 250, List.of(
                    new AttrSeed("Borra Caves", "Nature", "Million-year-old limestone caves featuring dramatic stalactites and stalagmites.", 18.2804, 83.0384, 80, 2.0, "MORNING"),
                    new AttrSeed("Araku Coffee Museum", "Heritage", "Interactive gallery detailing Eastern Ghats coffee cultivation and tasting.", 18.3264, 82.8732, 30, 1.5, "AFTERNOON"),
                    new AttrSeed("Katiki Waterfalls", "Nature", "Scenic forest cascade near Borra Caves reachable by a short trek.", 18.2683, 83.0211, 0, 2.0, "EVENING")
                )),

            // 2. Arunachal Pradesh (STATE)
            new DestSeed("Tawang", "Arunachal Pradesh", "STATE", "Tawang", "MOUNTAIN",
                "High-altitude Himalayan town bordering Bhutan and Tibet, home to India's largest monastery and alpine lakes.",
                27.5861, 91.8594, "Mar - Oct", 1800, 700, 900, 200, List.of(
                    new AttrSeed("Tawang Monastery", "Spiritual", "17th-century Gelugpa Buddhist monastery overlooking the Tawang Chu valley.", 27.5860, 91.8576, 0, 2.5, "MORNING"),
                    new AttrSeed("Sela Pass", "Mountain", "Dramatic snow-bound mountain pass at 13,700 ft with turquoise Sela Lake.", 27.5042, 92.1045, 0, 2.0, "AFTERNOON"),
                    new AttrSeed("Tawang War Memorial", "Heritage", "Stupa-shaped memorial honouring soldiers of the 1962 conflict.", 27.5825, 91.8698, 0, 1.0, "EVENING")
                )),
            new DestSeed("Ziro Valley", "Arunachal Pradesh", "STATE", "Ziro", "NATURE",
                "UNESCO-tentative emerald plateau known for terraced rice-fish farming, pine ridges, and Apatani culture.",
                27.5449, 93.8196, "Mar - Oct", 1500, 600, 700, 150, List.of(
                    new AttrSeed("Talley Valley Wildlife Sanctuary", "Wildlife", "Sub-alpine bamboo and silver fir reserve with rich birdlife.", 27.5300, 93.9000, 100, 3.0, "MORNING"),
                    new AttrSeed("Meghna Cave Temple", "Spiritual", "Hilltop cave shrine with sweeping valley views.", 27.5600, 93.8250, 0, 1.5, "AFTERNOON"),
                    new AttrSeed("Hong Village", "Heritage", "Traditional Apatani settlement noted for unique wooden dwellings.", 27.5649, 93.8543, 0, 2.0, "EVENING")
                )),

            // 3. Assam (STATE)
            new DestSeed("Kaziranga", "Assam", "STATE", "Bokakhat", "WILDLIFE",
                "UNESCO World Heritage floodplain sanctuary famed for the world's largest population of greater one-horned rhinoceros.",
                26.5775, 93.1711, "Nov - Apr", 2000, 700, 900, 500, List.of(
                    new AttrSeed("Kaziranga Central Range", "Wildlife", "Core tall-grassland safari zone around Kohora with rhino and elephant sightings.", 26.5830, 93.3680, 100, 3.5, "MORNING"),
                    new AttrSeed("Kaziranga Orchid Park", "Nature", "Biodiversity park showcasing hundreds of Northeast Indian orchid species.", 26.5812, 93.4125, 100, 1.5, "AFTERNOON"),
                    new AttrSeed("Hathikuli Tea Estate", "Nature", "Organic Assam tea plantation on the park's scenic edge.", 26.5680, 93.3100, 0, 1.5, "EVENING")
                )),
            new DestSeed("Guwahati", "Assam", "STATE", "Guwahati", "SPIRITUAL",
                "Gateway to Northeast India resting along the mighty Brahmaputra river with ancient Shakti temples and island shrines.",
                26.1445, 91.7362, "Oct - Apr", 1500, 600, 450, 200, List.of(
                    new AttrSeed("Kamakhya Temple", "Spiritual", "Revered hilltop Shakti Peetha known for distinctive Assamese domes.", 26.1664, 91.7055, 0, 2.5, "MORNING"),
                    new AttrSeed("Umananda Island Temple", "Spiritual", "Serene peacock island shrine reached by short Brahmaputra ferry.", 26.1965, 91.7450, 20, 2.0, "AFTERNOON"),
                    new AttrSeed("Brahmaputra Riverfront", "Nature", "Breezy sunset promenade overlooking the wide river channel.", 26.1912, 91.7418, 0, 1.5, "EVENING")
                )),

            // 4. Bihar (STATE)
            new DestSeed("Bodh Gaya", "Bihar", "STATE", "Bodh Gaya", "SPIRITUAL",
                "Sacred Buddhist pilgrimage town where Siddhartha Gautama attained enlightenment under the Bodhi Tree.",
                24.6961, 84.9912, "Oct - Mar", 1100, 450, 350, 150, List.of(
                    new AttrSeed("Mahabodhi Temple Complex", "Spiritual", "UNESCO site marking the spot of Buddha's enlightenment with the sacred Bodhi Tree.", 24.6959, 84.9914, 0, 2.5, "MORNING"),
                    new AttrSeed("Great Buddha Statue", "Heritage", "80-foot sandstone statue surrounded by peaceful monastery gardens.", 24.6901, 84.9822, 0, 1.0, "AFTERNOON"),
                    new AttrSeed("Dungeshwari Cave Temples", "Spiritual", "Ancient hillside meditation caves used before enlightenment.", 24.7185, 85.0526, 0, 2.0, "EVENING")
                )),
            new DestSeed("Nalanda & Rajgir", "Bihar", "STATE", "Rajgir", "HERITAGE",
                "Historic heartland of ancient Magadha featuring ruins of the world's earliest residential university and hilltop shrines.",
                25.1357, 85.4439, "Oct - Mar", 1200, 450, 400, 200, List.of(
                    new AttrSeed("Nalanda University Ruins", "Heritage", "UNESCO archaeological remains of red-brick stupas, viharas, and lecture halls.", 25.1357, 85.4439, 40, 2.5, "MORNING"),
                    new AttrSeed("Vishwa Shanti Stupa", "Spiritual", "White marble peace pagoda atop Ratnagiri Hill accessed by ropeway.", 25.0020, 85.4215, 120, 2.0, "AFTERNOON"),
                    new AttrSeed("Venu Vana Park", "Nature", "Tranquil bamboo grove park surrounding Karanda Tank.", 25.0181, 85.4213, 20, 1.5, "EVENING")
                )),

            // 5. Chhattisgarh (STATE)
            new DestSeed("Jagdalpur (Bastar)", "Chhattisgarh", "STATE", "Jagdalpur", "NATURE",
                "Cultural hub of Bastar region surrounded by horseshoe waterfalls, dense sal forests, and artisan crafts.",
                19.0771, 82.0252, "Sep - Feb", 1200, 500, 550, 150, List.of(
                    new AttrSeed("Chitrakote Falls", "Nature", "India's widest horseshoe waterfall roaring over the Indravati river.", 19.2067, 81.7010, 20, 2.5, "MORNING"),
                    new AttrSeed("Kanger Valley National Park", "Wildlife", "Biodiverse forest sanctuary containing limestone caves and waterfalls.", 18.8750, 81.9700, 100, 3.0, "AFTERNOON"),
                    new AttrSeed("Tirathgarh Waterfalls", "Nature", "Multi-tiered white cascade set amid lush green cliffs.", 18.9130, 81.8690, 20, 1.5, "EVENING")
                )),
            new DestSeed("Sirpur", "Chhattisgarh", "STATE", "Mahasamund", "HERITAGE",
                "Ancient riverside archaeological town along the Mahanadi showcasing brick temples and Buddhist monasteries.",
                21.3450, 82.1780, "Oct - Mar", 1000, 400, 450, 100, List.of(
                    new AttrSeed("Laxman Temple", "Heritage", "Finely carved 7th-century red-brick shrine standing on a high platform.", 21.3441, 82.1786, 25, 1.5, "MORNING"),
                    new AttrSeed("Anand Prabhu Kuti Vihar", "Heritage", "Excavated Buddhist monastery featuring monolithic Buddha imagery.", 21.3422, 82.1731, 0, 1.5, "AFTERNOON"),
                    new AttrSeed("Barnawapara Wildlife Viewpoint", "Wildlife", "Forest sanctuary zone east of Sirpur known for bison and spotted deer.", 21.4040, 82.4230, 100, 2.5, "EVENING")
                )),

            // 6. Goa (STATE)
            new DestSeed("North Goa", "Goa", "STATE", "Panaji", "BEACH",
                "Lively coastline pairing historic Portuguese sea forts, Latin-quarter lanes, and palm-lined golden beaches.",
                15.5494, 73.7535, "Nov - Feb", 2200, 900, 650, 300, List.of(
                    new AttrSeed("Fort Aguada", "Heritage", "17th-century coastal fortress and lighthouse overlooking the Mandovi mouth.", 15.4926, 73.7736, 50, 1.5, "MORNING"),
                    new AttrSeed("Fontainhas Latin Quarter", "Heritage", "Pastel heritage neighborhood in Panaji preserving Indo-Portuguese architecture.", 15.4959, 73.8305, 0, 2.0, "AFTERNOON"),
                    new AttrSeed("Baga & Calangute Coast", "Beach", "Expansive sandy shoreline popular for sunsets and coastal cafes.", 15.5553, 73.7517, 0, 2.5, "EVENING")
                )),
            new DestSeed("South Goa", "Goa", "STATE", "Margao", "BEACH",
                "Tranquil stretch of crescent coves, colonial heritage churches, and lush spice estates.",
                15.0100, 74.0232, "Nov - Feb", 2400, 850, 600, 250, List.of(
                    new AttrSeed("Palolem Beach", "Beach", "Calm bay framed by forested headlands and wooden shore huts.", 15.0100, 74.0232, 0, 3.0, "MORNING"),
                    new AttrSeed("Basilica of Bom Jesus", "Heritage", "UNESCO Baroque church in Old Goa celebrated for gilded woodwork.", 15.5009, 73.9116, 0, 1.5, "AFTERNOON"),
                    new AttrSeed("Cabo de Rama Fort", "Heritage", "Clifftop ruin with sweeping Arabian Sea panoramas.", 15.0888, 73.9218, 0, 1.5, "EVENING")
                )),

            // 7. Gujarat (STATE)
            new DestSeed("Rann of Kutch", "Gujarat", "STATE", "Bhuj", "NATURE",
                "Surreal white salt desert stretching to the horizon, famed for handicraft villages and full-moon vistas.",
                23.7337, 69.8597, "Nov - Feb", 2000, 700, 800, 200, List.of(
                    new AttrSeed("Great Rann White Desert", "Nature", "Vast shimmering salt marsh near Dhordo creating mirror-like horizons.", 23.8290, 69.5120, 100, 3.0, "EVENING"),
                    new AttrSeed("Kalo Dungar (Black Hill)", "Nature", "Highest viewpoint in Kutch overlooking the endless salt flats.", 23.9242, 69.8112, 0, 1.5, "AFTERNOON"),
                    new AttrSeed("Aina Mahal & Prag Mahal", "Heritage", "Mirror-lined palace and Gothic sandstone clocktower in Bhuj.", 23.2535, 69.6693, 50, 2.0, "MORNING")
                )),
            new DestSeed("Gir National Park", "Gujarat", "STATE", "Sasan Gir", "WILDLIFE",
                "Dry deciduous forest sanctuary and the last natural habitat of the majestic Asiatic lion.",
                21.1243, 70.8242, "Dec - Mar", 2200, 700, 900, 600, List.of(
                    new AttrSeed("Gir Jungle Trail", "Wildlife", "Guided jeep safari zone across teak forests and riverbeds.", 21.1670, 70.7930, 800, 3.5, "MORNING"),
                    new AttrSeed("Devalia Safari Park", "Wildlife", "Bounded interpretation zone guaranteeing sighting of lions and antelope.", 21.1611, 70.5786, 200, 2.0, "AFTERNOON"),
                    new AttrSeed("Somnath Temple Coast", "Spiritual", "Historic coastal Jyotirlinga temple facing the Arabian Sea.", 20.8880, 70.4010, 0, 2.0, "EVENING")
                )),

            // 8. Haryana (STATE)
            new DestSeed("Kurukshetra", "Haryana", "STATE", "Kurukshetra", "HERITAGE",
                "Ancient historical land featuring sacred tanks, archaeological museums, and serene temple complexes.",
                29.9695, 76.8783, "Oct - Mar", 1100, 450, 350, 150, List.of(
                    new AttrSeed("Brahma Sarovar", "Spiritual", "Expansive stone-rimmed water tank illuminated beautifully at dusk.", 29.9628, 76.8350, 0, 1.5, "EVENING"),
                    new AttrSeed("Jyotisar", "Heritage", "Sacred site shaded by an ancient banyan tree and marble shrine.", 29.9622, 76.7745, 0, 1.5, "MORNING"),
                    new AttrSeed("Krishna Museum", "Heritage", "Curated gallery of manuscripts, sculptures, and regional archaeology.", 29.9675, 76.8371, 30, 2.0, "AFTERNOON")
                )),
            new DestSeed("Morni Hills", "Haryana", "STATE", "Panchkula", "NATURE",
                "Haryana's peaceful Shivalik foothill retreat offering pine trails, twin lakes, and fort ruins.",
                30.6922, 77.0819, "Sep - Mar", 1400, 500, 450, 100, List.of(
                    new AttrSeed("Tikkar Taal", "Nature", "Twin emerald hillside lakes framed by walking trails and boating.", 30.6844, 77.0681, 0, 2.5, "MORNING"),
                    new AttrSeed("Morni Fort", "Heritage", "Restored hilltop fort overlooking the Ghaggar river valley.", 30.6940, 77.0835, 0, 1.5, "AFTERNOON"),
                    new AttrSeed("Adventure Park Trail", "Adventure", "Scenic ridge trail through chir pine forest.", 30.6890, 77.0750, 50, 1.5, "EVENING")
                )),

            // 9. Himachal Pradesh (STATE)
            new DestSeed("Manali", "Himachal Pradesh", "STATE", "Manali", "MOUNTAIN",
                "Alpine valley along the Beas River surrounded by cedar forests, snow-capped peaks, and mountain passes.",
                32.2432, 77.1892, "Oct - Jun", 1800, 700, 700, 250, List.of(
                    new AttrSeed("Hadimba Devi Temple", "Spiritual", "Four-tiered pagoda shrine set inside quiet cedar groves.", 32.2484, 77.1809, 0, 1.5, "MORNING"),
                    new AttrSeed("Solang Valley", "Adventure", "High-altitude amphitheater popular for ropeway views and paragliding.", 32.3166, 77.1574, 0, 3.0, "AFTERNOON"),
                    new AttrSeed("Old Manali Bridge & Lanes", "Nature", "Riverside village lanes lined with apple orchards and craft shops.", 32.2564, 77.1771, 0, 2.0, "EVENING")
                )),
            new DestSeed("Shimla", "Himachal Pradesh", "STATE", "Shimla", "MOUNTAIN",
                "Former summer capital draped across deodar ridges with colonial promenades and mountain railway vistas.",
                31.1048, 77.1734, "Mar - Jun, Oct - Jan", 1900, 700, 600, 200, List.of(
                    new AttrSeed("The Ridge & Christ Church", "Heritage", "Open esplanade with neo-Gothic church and Himalayan skyline views.", 31.1044, 77.1757, 0, 2.0, "EVENING"),
                    new AttrSeed("Jakhoo Temple", "Spiritual", "Forest hilltop sanctuary reachable by scenic trek or ropeway.", 31.1008, 77.1845, 0, 2.0, "MORNING"),
                    new AttrSeed("Viceregal Lodge", "Heritage", "Stone heritage mansion surrounded by terraced botanical gardens.", 31.1041, 77.1419, 50, 2.0, "AFTERNOON")
                )),

            // 10. Jharkhand (STATE)
            new DestSeed("Ranchi", "Jharkhand", "STATE", "Ranchi", "NATURE",
                "City of waterfalls perched on the Chota Nagpur plateau with forested gorges and hillside parks.",
                23.3441, 85.3096, "Oct - Mar", 1300, 500, 450, 150, List.of(
                    new AttrSeed("Hundru Falls", "Nature", "98-meter Subarnarekha river cascade surrounded by rocky gorges.", 23.4508, 85.6502, 20, 2.5, "MORNING"),
                    new AttrSeed("Dassam Falls", "Nature", "Ten-stream waterfall plunging into a serene rock pool.", 23.1449, 85.4661, 20, 2.0, "AFTERNOON"),
                    new AttrSeed("Pahari Mandir", "Spiritual", "Hilltop Shiva shrine offering 360-degree views of Ranchi city.", 23.3756, 85.3112, 0, 1.5, "EVENING")
                )),
            new DestSeed("Deoghar", "Jharkhand", "STATE", "Deoghar", "SPIRITUAL",
                "Historic pilgrimage town set amid forested hills, famed for Jyotirlinga worship and serene ropeway peaks.",
                24.4828, 86.7000, "Oct - Mar", 1100, 450, 350, 150, List.of(
                    new AttrSeed("Baidyanath Dham Temple", "Spiritual", "Revered ancient Jyotirlinga complex in the heart of Deoghar.", 24.4926, 86.7000, 0, 2.5, "MORNING"),
                    new AttrSeed("Trikut Hills", "Adventure", "Three-peaked forested hill offering panoramic ropeway vistas.", 24.5130, 86.8170, 120, 2.5, "AFTERNOON"),
                    new AttrSeed("Nandan Pahar", "Nature", "Gentle ridge park overlooking Deoghar town at sunset.", 24.4864, 86.6780, 20, 1.5, "EVENING")
                )),

            // 11. Karnataka (STATE)
            new DestSeed("Hampi", "Karnataka", "STATE", "Hosapete", "HERITAGE",
                "Surreal boulder-strewn landscape preserving grand stone temples and bazaars of the Vijayanagara Empire.",
                15.3350, 76.4600, "Oct - Feb", 1400, 550, 450, 200, List.of(
                    new AttrSeed("Virupaksha Temple", "Spiritual", "Living 7th-century temple with soaring gateway beside the Tungabhadra.", 15.3350, 76.4600, 0, 2.0, "MORNING"),
                    new AttrSeed("Vittala Temple & Stone Chariot", "Heritage", "Iconic carved stone chariot and resonant musical pillars.", 15.3418, 76.4754, 40, 2.5, "AFTERNOON"),
                    new AttrSeed("Matanga Hill Sunset", "Nature", "Rocky hilltop offering sweeping golden views over Hampi ruins.", 15.3338, 76.4648, 0, 1.5, "EVENING")
                )),
            new DestSeed("Mysuru", "Karnataka", "STATE", "Mysuru", "HERITAGE",
                "Cultural capital renowned for royal Indo-Saracenic palaces, silk bazaars, and sandalwood heritage.",
                12.2958, 76.6394, "Oct - Mar", 1600, 600, 450, 250, List.of(
                    new AttrSeed("Mysore Palace", "Heritage", "Opulent royal residence illuminated by nearly 100,000 golden bulbs.", 12.3052, 76.6552, 100, 2.5, "MORNING"),
                    new AttrSeed("Chamundi Hill Temple", "Spiritual", "Hilltop shrine reached via 1,000 steps or winding scenic road.", 12.2724, 76.6708, 0, 2.0, "AFTERNOON"),
                    new AttrSeed("Brindavan Gardens", "Nature", "Symmetrical terraced gardens featuring musical fountain displays.", 12.4216, 76.5731, 50, 2.0, "EVENING")
                )),
            new DestSeed("Coorg (Kodagu)", "Karnataka", "STATE", "Madikeri", "NATURE",
                "Misty Western Ghats coffee country celebrated for waterfalls, evergreen peaks, and Kodava hospitality.",
                12.4244, 75.7382, "Oct - Apr", 1900, 650, 650, 200, List.of(
                    new AttrSeed("Abbey Falls", "Nature", "Coffee-estate cascade crossed by a scenic hanging bridge.", 12.4562, 75.7166, 20, 1.5, "MORNING"),
                    new AttrSeed("Raja's Seat", "Nature", "Cliffside garden gazebo looking across rolling misty valleys.", 12.4146, 75.7365, 20, 1.5, "EVENING"),
                    new AttrSeed("Dubare Elephant Camp", "Wildlife", "Riverside forest camp along the Kaveri offering nature walks.", 12.3712, 75.9041, 100, 2.5, "AFTERNOON")
                )),

            // 12. Kerala (STATE)
            new DestSeed("Alleppey (Alappuzha)", "Kerala", "STATE", "Alappuzha", "NATURE",
                "Tranquil Venice of the East threaded with palm-shaded canals, paddy fields, and traditional houseboats.",
                9.4981, 76.3388, "Nov - Feb", 2200, 750, 600, 300, List.of(
                    new AttrSeed("Vembanad Backwaters Cruise", "Nature", "Calm lagoon cruise past emerald coconut groves and village jetties.", 9.5200, 76.3600, 500, 4.0, "MORNING"),
                    new AttrSeed("Alappuzha Lighthouse & Beach", "Beach", "Historic 1862 striped lighthouse above a sweeping sandy shore.", 9.4930, 76.3186, 30, 2.0, "EVENING"),
                    new AttrSeed("Pathiramanal Island", "Wildlife", "Quiet migratory bird island accessible by country boat.", 9.6186, 76.3845, 0, 2.0, "AFTERNOON")
                )),
            new DestSeed("Munnar", "Kerala", "STATE", "Munnar", "MOUNTAIN",
                "Emerald tea-garden hill station perched in the Western Ghats, blessed with misty shoals and rare wildlife.",
                10.0889, 77.0595, "Sep - Mar", 2000, 650, 650, 250, List.of(
                    new AttrSeed("Eravikulam National Park", "Wildlife", "High-altitude rolling meadow sanctuary home to the Nilgiri tahr.", 10.1558, 77.0616, 200, 3.0, "MORNING"),
                    new AttrSeed("KDHP Tea Museum", "Heritage", "Working estate gallery demonstrating classic tea processing.", 10.0970, 77.0510, 125, 1.5, "AFTERNOON"),
                    new AttrSeed("Mattupetty Dam & Echo Point", "Nature", "Mirror-still mountain reservoir framed by terraced tea slopes.", 10.1066, 77.1235, 20, 2.0, "EVENING")
                )),

            // 13. Madhya Pradesh (STATE)
            new DestSeed("Khajuraho", "Madhya Pradesh", "STATE", "Khajuraho", "HERITAGE",
                "UNESCO medieval temple group celebrated worldwide for intricate sandstone carvings and serene gardens.",
                24.8318, 79.9199, "Oct - Mar", 1600, 600, 450, 200, List.of(
                    new AttrSeed("Western Group of Temples", "Heritage", "Masterpiece Kandariya Mahadeva and Lakshmana sandstone temples.", 24.8529, 79.9199, 40, 3.0, "MORNING"),
                    new AttrSeed("Eastern Jain Temple Group", "Spiritual", "Peaceful carved stone temples set amid quiet village lanes.", 24.8475, 79.9390, 0, 1.5, "AFTERNOON"),
                    new AttrSeed("Raneh Falls Canyon", "Nature", "Dramatic volcanic rock canyon with multi-colored granite cliffs.", 24.8944, 80.1111, 50, 2.0, "EVENING")
                )),
            new DestSeed("Ujjain & Indore", "Madhya Pradesh", "STATE", "Ujjain", "SPIRITUAL",
                "Ancient Malwa cultural corridor pairing sacred Shipra river ghats with historic palaces and famous street cuisine.",
                23.1765, 75.7885, "Oct - Mar", 1400, 550, 400, 150, List.of(
                    new AttrSeed("Mahakaleshwar Temple", "Spiritual", "Revered riverside Jyotirlinga complex and scenic Mahakal Lok corridor.", 23.1828, 75.7682, 0, 2.5, "MORNING"),
                    new AttrSeed("Ram Ghat", "Spiritual", "Historic river steps hosting serene evening lamps along the Shipra.", 23.1870, 75.7634, 0, 1.5, "EVENING"),
                    new AttrSeed("Rajwada Palace Indore", "Heritage", "Seven-story Holkar era landmark combining Maratha and Mughal arches.", 22.7186, 75.8548, 20, 1.5, "AFTERNOON")
                )),

            // 14. Maharashtra (STATE)
            new DestSeed("Mumbai", "Maharashtra", "STATE", "Mumbai", "HERITAGE",
                "Vibrant Arabian Sea metropolis uniting Victorian Gothic facades, coastal promenades, and ancient rock-cut caves.",
                18.9220, 72.8347, "Nov - Feb", 2500, 900, 600, 300, List.of(
                    new AttrSeed("Gateway of India", "Heritage", "Iconic basalt harbour arch overlooking ferry docks and sea breeze.", 18.9220, 72.8347, 0, 1.5, "MORNING"),
                    new AttrSeed("Elephanta Caves", "Heritage", "UNESCO island rock-cut Shiva temples accessed by harbour boat.", 18.9633, 72.9315, 40, 3.0, "AFTERNOON"),
                    new AttrSeed("Marine Drive", "Nature", "Sweeping Queen's Necklace bayfront promenade gleaming at sunset.", 18.9430, 72.8235, 0, 1.5, "EVENING")
                )),
            new DestSeed("Ajanta & Ellora (Aurangabad)", "Maharashtra", "STATE", "Chhatrapati Sambhajinagar", "HERITAGE",
                "Twin UNESCO rock-cut temple and monastery complexes sculpted straight out of basalt cliffs over millennia.",
                20.0258, 75.1790, "Oct - Mar", 1500, 550, 600, 250, List.of(
                    new AttrSeed("Ellora Kailasa Temple", "Heritage", "Colossal monolithic rock-cut temple carved from top to bottom.", 20.0238, 75.1790, 40, 3.0, "MORNING"),
                    new AttrSeed("Ajanta Caves", "Heritage", "Horseshoe cliff caves renowned for timeless Buddhist frescoes.", 20.5519, 75.7033, 40, 3.5, "AFTERNOON"),
                    new AttrSeed("Bibi Ka Maqbara", "Heritage", "Elegant white-marble domed mausoleum surrounded by Mughal gardens.", 19.9015, 75.3202, 25, 1.5, "EVENING")
                )),

            // 15. Manipur (STATE)
            new DestSeed("Loktak Lake & Imphal", "Manipur", "STATE", "Imphal", "NATURE",
                "Home to the world's only floating national park, tranquil hills, and vibrant Manipuri heritage.",
                24.5594, 93.8168, "Oct - Mar", 1400, 500, 550, 200, List.of(
                    new AttrSeed("Loktak Lake & Sendra Island", "Nature", "Expansive freshwater lake dotted with floating phumdi islands.", 24.5139, 93.7972, 20, 2.5, "MORNING"),
                    new AttrSeed("Keibul Lamjao National Park", "Wildlife", "Floating sanctuary safeguarding the endangered sangai deer.", 24.4770, 93.8280, 100, 2.5, "AFTERNOON"),
                    new AttrSeed("Kangla Fort", "Heritage", "Historic riverfront royal complex celebrating Meitei heritage.", 24.8074, 93.9442, 20, 1.5, "EVENING")
                )),
            new DestSeed("Ukhrul", "Manipur", "STATE", "Ukhrul", "MOUNTAIN",
                "Cool Tangkhul Naga hill town celebrated for seasonal Shirui lilies, caves, and cloud-swept ridges.",
                25.0968, 94.3617, "Apr - Jun, Oct - Nov", 1300, 500, 600, 150, List.of(
                    new AttrSeed("Shirui Kashong Peak", "Mountain", "Scenic ridge famous for the rare endemic Shirui lily blooms.", 25.1180, 94.4550, 0, 3.0, "MORNING"),
                    new AttrSeed("Khangkhui Mangsor Cave", "Nature", "Ancient natural limestone cavern rich in local folklore.", 25.0430, 94.4050, 20, 2.0, "AFTERNOON")
                )),

            // 16. Meghalaya (STATE)
            new DestSeed("Shillong", "Meghalaya", "STATE", "Shillong", "MOUNTAIN",
                "Scotland of the East set amidst rolling pine hills, music cafes, sparkling lakes, and waterfalls.",
                25.5788, 91.8933, "Sep - May", 1700, 600, 600, 200, List.of(
                    new AttrSeed("Umiam Lake", "Nature", "Sweeping turquoise reservoir ringed by forested Khasi slopes.", 25.6626, 91.9061, 20, 2.0, "MORNING"),
                    new AttrSeed("Elephant Falls", "Nature", "Three-tiered fern-draped woodland waterfall just outside town.", 25.5364, 91.8226, 20, 1.5, "AFTERNOON"),
                    new AttrSeed("Ward's Lake", "Nature", "Calm horseshoe botanical lake lined with timber footbridges.", 25.5764, 91.8861, 20, 1.5, "EVENING")
                )),
            new DestSeed("Cherrapunji (Sohra)", "Meghalaya", "STATE", "Sohra", "NATURE",
                "Cloud-drenched plateau famed for roaring canyon waterfalls and bio-engineered living root bridges.",
                25.2702, 91.7323, "Oct - Apr", 1700, 600, 700, 200, List.of(
                    new AttrSeed("Double Decker Living Root Bridge", "Adventure", "Iconic multi-tiered rubber-tree root bridge reached via Nongriat trail.", 25.2508, 91.6738, 20, 4.0, "MORNING"),
                    new AttrSeed("Nohkalikai Falls", "Nature", "India's tallest plunge waterfall dropping into an emerald pool.", 25.2753, 91.6860, 20, 1.5, "AFTERNOON"),
                    new AttrSeed("Mawsmai Cave", "Nature", "Accessible lit limestone cave filled with dramatic rock formations.", 25.2435, 91.7241, 40, 1.5, "EVENING")
                )),

            // 17. Mizoram (STATE)
            new DestSeed("Aizawl", "Mizoram", "STATE", "Aizawl", "MOUNTAIN",
                "Dramatic ridge-top capital looking out across deep emerald valleys, serene bamboo groves, and warm hospitality.",
                23.7271, 92.7176, "Oct - Mar", 1500, 550, 500, 150, List.of(
                    new AttrSeed("Durtlang Hills Viewpoint", "Mountain", "Cliffside vantage revealing Aizawl's tiered houses along the skyline.", 23.7810, 92.7280, 0, 1.5, "EVENING"),
                    new AttrSeed("Reiek Heritage Village", "Heritage", "Restored traditional Mizo huts perched on a cloud-kissed hilltop.", 23.6940, 92.6030, 30, 3.0, "MORNING"),
                    new AttrSeed("Mizoram State Museum", "Heritage", "Compact ethnographic museum showcasing handlooms and tribal history.", 23.7367, 92.7179, 20, 1.5, "AFTERNOON")
                )),
            new DestSeed("Champhai", "Mizoram", "STATE", "Champhai", "NATURE",
                "Scenic valley near the Myanmar border renowned for terraced rice fields, vineyards, and heart-shaped lakes.",
                23.4566, 93.3292, "Oct - Mar", 1300, 450, 600, 100, List.of(
                    new AttrSeed("Murlen National Park", "Wildlife", "Sub-tropical pine and orchid reserve along misty eastern slopes.", 23.6330, 93.2830, 50, 3.0, "MORNING"),
                    new AttrSeed("Rih Dil Viewpoint", "Nature", "Panoramic border ridge looking over the serene valley basin.", 23.3680, 93.3890, 0, 2.0, "AFTERNOON")
                )),

            // 18. Nagaland (STATE)
            new DestSeed("Kohima", "Nagaland", "STATE", "Kohima", "HERITAGE",
                "Hilltop Naga capital blending living heritage villages, dramatic mountain trails, and moving history.",
                25.6751, 94.1086, "Oct - May", 1600, 550, 550, 150, List.of(
                    new AttrSeed("Kisama Heritage Village", "Heritage", "Traditional tribal amphitheater showcasing morung architecture.", 25.6020, 94.1135, 30, 2.0, "AFTERNOON"),
                    new AttrSeed("Dzukou Valley Trailhead", "Adventure", "High-altitude valley famed for emerald bamboo slopes and lilies.", 25.5567, 94.0616, 100, 4.0, "MORNING"),
                    new AttrSeed("Kohima War Cemetery", "Heritage", "Peaceful manicured hillside memorial with panoramic mountain backdrop.", 25.6675, 94.1014, 0, 1.5, "EVENING")
                )),
            new DestSeed("Mokokchung", "Nagaland", "STATE", "Mokokchung", "HERITAGE",
                "Cultural heart of the Ao Naga community celebrated for warm villages, hilltop vistas, and folk music.",
                26.3220, 94.5136, "Oct - Apr", 1300, 450, 550, 100, List.of(
                    new AttrSeed("Longkhum Village", "Heritage", "Cloud-wrapped ridge village famed for handloom weavers and rhododendrons.", 26.2790, 94.4580, 0, 2.5, "MORNING"),
                    new AttrSeed("Mokokchung Park", "Nature", "Central hillside viewpoint overlooking terraced valley ridges.", 26.3230, 94.5210, 0, 1.5, "EVENING")
                )),

            // 19. Odisha (STATE)
            new DestSeed("Puri & Konark", "Odisha", "STATE", "Puri", "SPIRITUAL",
                "Sacred Bay of Bengal coastline uniting timeless temple architecture, golden sand beaches, and artisan crafts.",
                19.8135, 85.8312, "Oct - Mar", 1500, 550, 450, 200, List.of(
                    new AttrSeed("Konark Sun Temple", "Heritage", "UNESCO 13th-century stone chariot temple with exquisitely carved wheels.", 19.8876, 86.0945, 40, 2.5, "MORNING"),
                    new AttrSeed("Jagannath Temple Puri", "Spiritual", "Historic Char Dham temple towering over the heart of Puri.", 19.8049, 85.8179, 0, 2.0, "AFTERNOON"),
                    new AttrSeed("Golden Beach Puri", "Beach", "Clean Blue Flag shoreline ideal for sunrise and evening walks.", 19.7982, 85.8249, 0, 1.5, "EVENING")
                )),
            new DestSeed("Chilika Lake", "Odisha", "STATE", "Barkul", "WILDLIFE",
                "Asia's largest brackish water lagoon, sanctuary to Irrawaddy dolphins and winter migratory birds.",
                19.7100, 85.3167, "Nov - Feb", 1400, 550, 500, 250, List.of(
                    new AttrSeed("Satapada Dolphin Sanctuary", "Wildlife", "Boat trail across the lagoon mouth known for Irrawaddy dolphins.", 19.6710, 85.4420, 250, 3.0, "MORNING"),
                    new AttrSeed("Kalijai Island Temple", "Spiritual", "Serene lagoon island shrine reached by short ferry ride.", 19.6644, 85.1973, 0, 2.0, "AFTERNOON")
                )),

            // 20. Punjab (STATE)
            new DestSeed("Amritsar", "Punjab", "STATE", "Amritsar", "SPIRITUAL",
                "Soulful Sikh heritage center famed for glowing marble architecture, warm hospitality, and vibrant bazaars.",
                31.6340, 74.8723, "Oct - Mar", 1500, 600, 400, 150, List.of(
                    new AttrSeed("Golden Temple (Harmandir Sahib)", "Spiritual", "Radiant gold-leaf shrine reflected serenely in the sacred Amrit Sarovar.", 31.6200, 74.8765, 0, 3.0, "MORNING"),
                    new AttrSeed("Jallianwala Bagh", "Heritage", "Historic walled garden and memorial honoring India's freedom struggle.", 31.6206, 74.8801, 0, 1.5, "AFTERNOON"),
                    new AttrSeed("Heritage Street & Partition Museum", "Heritage", "Restored pedestrian boulevard leading to moving historical archives.", 31.6250, 74.8790, 20, 2.0, "EVENING")
                )),
            new DestSeed("Anandpur Sahib", "Punjab", "STATE", "Rupnagar", "HERITAGE",
                "Historic Shivalik foothill town featuring architectural museums and revered Sikh gurdwaras.",
                31.2356, 76.4988, "Oct - Mar", 1200, 450, 400, 100, List.of(
                    new AttrSeed("Virasat-e-Khalsa", "Heritage", "Award-winning contemporary museum chronicling 500 years of Punjab history.", 31.2371, 76.5060, 0, 2.5, "MORNING"),
                    new AttrSeed("Takht Sri Kesgarh Sahib", "Spiritual", "Peaceful white-domed riverside shrine in the center of town.", 31.2345, 76.4995, 0, 1.5, "AFTERNOON")
                )),

            // 21. Rajasthan (STATE)
            new DestSeed("Jaipur", "Rajasthan", "STATE", "Jaipur", "HERITAGE",
                "The Pink City crowned by hilltop sandstone forts, royal observatories, and vibrant hand-block craft bazaars.",
                26.9124, 75.7873, "Oct - Mar", 1800, 650, 500, 300, List.of(
                    new AttrSeed("Amber Fort", "Heritage", "Grand hillside sandstone citadel reflecting over Maota Lake.", 26.9855, 75.8513, 100, 3.0, "MORNING"),
                    new AttrSeed("Hawa Mahal & Jantar Mantar", "Heritage", "Honeycombed palace facade and UNESCO astronomical instruments.", 26.9239, 75.8267, 50, 2.0, "AFTERNOON"),
                    new AttrSeed("Nahargarh Fort Sunset Point", "Nature", "Aravalli cliff ramparts glowing over the entire Jaipur skyline.", 26.9373, 75.8155, 50, 1.5, "EVENING")
                )),
            new DestSeed("Udaipur", "Rajasthan", "STATE", "Udaipur", "HERITAGE",
                "Romantic City of Lakes framed by white marble palaces, Aravalli peaks, and tranquil boat rides.",
                24.5854, 73.7125, "Oct - Mar", 2100, 750, 550, 350, List.of(
                    new AttrSeed("City Palace Udaipur", "Heritage", "Towering granite-and-marble royal complex above Lake Pichola.", 24.5764, 73.6835, 300, 3.0, "MORNING"),
                    new AttrSeed("Saheliyon-ki-Bari", "Nature", "Tranquil fountain courtyard garden shaded by marble pavilions.", 24.6029, 73.6852, 20, 1.5, "AFTERNOON"),
                    new AttrSeed("Lake Pichola Boat Ride", "Nature", "Golden-hour wooden boat loop past shimmering island palaces.", 24.5720, 73.6790, 400, 1.5, "EVENING")
                )),
            new DestSeed("Jaisalmer", "Rajasthan", "STATE", "Jaisalmer", "HERITAGE",
                "Golden Desert City rising from the Thar sands with a living sandstone fort and intricately carved havelis.",
                26.9157, 70.9083, "Oct - Feb", 1800, 650, 600, 250, List.of(
                    new AttrSeed("Jaisalmer Fort (Sonar Quila)", "Heritage", "UNESCO living golden sandstone fort housing narrow craft alleys.", 26.9124, 70.9122, 50, 2.5, "MORNING"),
                    new AttrSeed("Patwon Ki Haveli", "Heritage", "Cluster of five exquisitely sculpted merchant mansions.", 26.9163, 70.9144, 100, 1.5, "AFTERNOON"),
                    new AttrSeed("Sam Sand Dunes", "Adventure", "Rolling Thar desert dunes famed for golden sunset horizons.", 26.8270, 70.5117, 0, 2.5, "EVENING")
                )),

            // 22. Sikkim (STATE)
            new DestSeed("Gangtok", "Sikkim", "STATE", "Gangtok", "MOUNTAIN",
                "Clean Himalayan capital overlooking Mount Kanchenjunga, monasteries, and glacial high-altitude lakes.",
                27.3389, 88.6065, "Mar - May, Oct - Dec", 1800, 650, 700, 200, List.of(
                    new AttrSeed("Tsomgo (Changu) Lake", "Mountain", "Glacial alpine lake at 12,313 ft framed by steep snowy cliffs.", 27.3742, 88.7619, 100, 3.0, "MORNING"),
                    new AttrSeed("Rumtek Monastery", "Spiritual", "Vibrant Tibetan Buddhist monastery rich in murals and architecture.", 27.2886, 88.5612, 20, 2.0, "AFTERNOON"),
                    new AttrSeed("MG Marg Promenade", "Nature", "Lively pedestrian town boulevard with mountain views and cafes.", 27.3314, 88.6138, 0, 1.5, "EVENING")
                )),
            new DestSeed("Pelling", "Sikkim", "STATE", "Pelling", "MOUNTAIN",
                "Tranquil West Sikkim hill town boasting close-up sunrises over Kanchenjunga and historic ruins.",
                27.3198, 88.2400, "Oct - May", 1600, 600, 650, 150, List.of(
                    new AttrSeed("Pemayangtse Monastery", "Spiritual", "17th-century monastery showcasing intricate wooden sculptures.", 27.3052, 88.2528, 20, 2.0, "MORNING"),
                    new AttrSeed("Khecheopalri Lake", "Nature", "Sacred forest-encircled wishing lake known for crystal reflection.", 27.3489, 88.1912, 20, 2.0, "AFTERNOON"),
                    new AttrSeed("Pelling Skywalk", "Adventure", "Glass-floor hillside walkway overlooking the Chenrezig statue.", 27.3142, 88.2345, 50, 1.5, "EVENING")
                )),

            // 23. Tamil Nadu (STATE)
            new DestSeed("Madurai", "Tamil Nadu", "STATE", "Madurai", "SPIRITUAL",
                "One of India's oldest living cities famous for rainbow-hued Dravidian temple towers and jasmine markets.",
                9.9252, 78.1198, "Oct - Mar", 1400, 500, 400, 150, List.of(
                    new AttrSeed("Meenakshi Amman Temple", "Spiritual", "Towering sculpted gopurams and pillared halls honoring Goddess Meenakshi.", 9.9195, 78.1193, 0, 3.0, "MORNING"),
                    new AttrSeed("Thirumalai Nayakkar Palace", "Heritage", "17th-century colonnaded courtyard combining Dravidian and Indo-Saracenic styles.", 9.9151, 78.1237, 20, 1.5, "AFTERNOON"),
                    new AttrSeed("Gandhi Memorial Museum", "Heritage", "Historic palace archive preserving India's independence story.", 9.9300, 78.1386, 0, 1.5, "EVENING")
                )),
            new DestSeed("Ooty (Udhagamandalam)", "Tamil Nadu", "STATE", "Ooty", "MOUNTAIN",
                "Classic Nilgiri hill station featuring botanical gardens, emerald tea estates, and misty toy train rides.",
                11.4102, 76.6950, "Oct - Jun", 1800, 600, 550, 200, List.of(
                    new AttrSeed("Government Botanical Garden", "Nature", "Lush 55-acre tiered park with centuries-old fossilized tree.", 11.4184, 76.7109, 50, 2.0, "MORNING"),
                    new AttrSeed("Doddabetta Peak", "Mountain", "Highest Nilgiri summit providing sweeping views through telescope house.", 11.4008, 76.7358, 20, 1.5, "AFTERNOON"),
                    new AttrSeed("Ooty Lake", "Nature", "Eucalyptus-bordered hill lake calm for late-afternoon boating.", 11.4064, 76.6881, 30, 1.5, "EVENING")
                )),
            new DestSeed("Rameswaram", "Tamil Nadu", "STATE", "Rameswaram", "SPIRITUAL",
                "Serene coastal island linked by sea bridge, celebrated for pillared temple corridors and turquoise shoals.",
                9.2876, 79.3129, "Oct - Apr", 1300, 500, 450, 150, List.of(
                    new AttrSeed("Ramanathaswamy Temple", "Spiritual", "Iconic temple renowned for the world's longest sculpted stone corridor.", 9.2881, 79.3174, 0, 2.5, "MORNING"),
                    new AttrSeed("Dhanushkodi Ghost Town", "Nature", "Narrow sandbar spit where the Bay of Bengal meets the Indian Ocean.", 9.1790, 79.4139, 0, 2.5, "AFTERNOON"),
                    new AttrSeed("Pamban Bridge Viewpoint", "Heritage", "Scenic sea-crossing bridge offering striking coastal horizons.", 9.2825, 79.2225, 0, 1.0, "EVENING")
                )),

            // 24. Telangana (STATE)
            new DestSeed("Hyderabad", "Telangana", "STATE", "Hyderabad", "HERITAGE",
                "City of Pearls blending Qutb Shahi granite forts, iconic arches, lakeside boulevards, and rich cuisine.",
                17.3850, 78.4867, "Oct - Feb", 1800, 700, 500, 250, List.of(
                    new AttrSeed("Charminar & Laad Bazaar", "Heritage", "16th-century four-minaret landmark surrounded by bangle alleys.", 17.3616, 78.4747, 25, 2.0, "MORNING"),
                    new AttrSeed("Golconda Fort", "Heritage", "Acoustic hilltop citadel overlooking royal gardens and city skyline.", 17.3833, 78.4011, 25, 3.0, "AFTERNOON"),
                    new AttrSeed("Hussain Sagar Lake", "Nature", "Heart-shaped urban lake shining with boats and sunset breezes.", 17.4239, 78.4738, 0, 1.5, "EVENING")
                )),
            new DestSeed("Warangal", "Telangana", "STATE", "Warangal", "HERITAGE",
                "Historic Kakatiya capital celebrated for UNESCO stone temples, majestic torana gateways, and serene lakes.",
                17.9689, 79.5941, "Oct - Mar", 1200, 450, 400, 150, List.of(
                    new AttrSeed("Ramappa Temple", "Heritage", "UNESCO floating-brick sandstone temple famed for sculpted dancers.", 18.2594, 79.9433, 25, 2.5, "MORNING"),
                    new AttrSeed("Warangal Fort", "Heritage", "Ancient circular citadel bearing iconic sculpted Kakatiya stone arches.", 17.9560, 79.6152, 25, 2.0, "AFTERNOON"),
                    new AttrSeed("Thousand Pillar Temple", "Spiritual", "Star-shaped Chalukyan granite shrine framed by Nandi pavilion.", 18.0038, 79.5746, 0, 1.5, "EVENING")
                )),

            // 25. Tripura (STATE)
            new DestSeed("Agartala", "Tripura", "STATE", "Agartala", "HERITAGE",
                "Peaceful capital decorated with neoclassical white palaces, temple lakes, and rich bamboo artistry.",
                23.8315, 91.2868, "Oct - Mar", 1300, 450, 400, 150, List.of(
                    new AttrSeed("Ujjayanta Palace", "Heritage", "Gleaming neoclassical palace and state museum beside twin ponds.", 23.8376, 91.2825, 20, 2.0, "MORNING"),
                    new AttrSeed("Neermahal Water Palace", "Heritage", "Dreamlike lake palace rising in the middle of Rudrasagar Lake.", 23.4932, 91.3204, 50, 2.5, "AFTERNOON"),
                    new AttrSeed("Tripura Sundari Temple", "Spiritual", "Serene red-brick Shakti temple mirrored in Kalyan Sagar.", 23.5196, 91.4847, 0, 1.5, "EVENING")
                )),
            new DestSeed("Unakoti", "Tripura", "STATE", "Kailashahar", "HERITAGE",
                "Mystic forested hillside filled with giant ancient rock-cut reliefs and forest cascades.",
                24.3168, 92.0670, "Oct - Mar", 1100, 400, 500, 100, List.of(
                    new AttrSeed("Unakoti Rock Carvings", "Heritage", "Monumental basalt cliff sculptures tucked amidst lush jungle trails.", 24.3168, 92.0670, 0, 3.0, "MORNING"),
                    new AttrSeed("Unakoti Waterfall Pool", "Nature", "Quiet forest stream pool shaded by bamboo groves.", 24.3190, 92.0700, 0, 1.5, "AFTERNOON")
                )),

            // 26. Uttar Pradesh (STATE)
            new DestSeed("Agra", "Uttar Pradesh", "STATE", "Agra", "HERITAGE",
                "Mughal jewel on the Yamuna river, home to three UNESCO World Heritage monuments of marble and sandstone.",
                27.1767, 78.0081, "Oct - Mar", 1700, 600, 500, 300, List.of(
                    new AttrSeed("Taj Mahal", "Heritage", "Timeless white marble mausoleum glowing softly at dawn.", 27.1751, 78.0421, 50, 3.0, "MORNING"),
                    new AttrSeed("Agra Fort", "Heritage", "Massive red-sandstone citadel overlooking the river bend.", 27.1795, 78.0211, 50, 2.5, "AFTERNOON"),
                    new AttrSeed("Mehtab Bagh", "Nature", "Riverside moonlight garden framed directly opposite the Taj.", 27.1801, 78.0420, 25, 1.5, "EVENING")
                )),
            new DestSeed("Varanasi", "Uttar Pradesh", "STATE", "Varanasi", "SPIRITUAL",
                "Ancient spiritual capital along the curving Ganges ghats, steeped in music, weaving, and dawn rituals.",
                25.3176, 82.9739, "Oct - Mar", 1400, 500, 400, 200, List.of(
                    new AttrSeed("Dashashwamedh Ghat", "Spiritual", "Vibrant central riverfront steps illuminated by evening Ganga Aarti.", 25.3068, 83.0104, 0, 2.0, "EVENING"),
                    new AttrSeed("Kashi Vishwanath Corridor", "Spiritual", "Restored heritage temple complex connecting directly to the ghats.", 25.3109, 83.0107, 0, 2.0, "MORNING"),
                    new AttrSeed("Sarnath Stupa", "Heritage", "Tranquil deer park where Buddha delivered his first sermon.", 25.3814, 83.0214, 25, 2.5, "AFTERNOON")
                )),
            new DestSeed("Ayodhya", "Uttar Pradesh", "STATE", "Ayodhya", "SPIRITUAL",
                "Historic Sarayu river city blending magnificent new temple architecture with peaceful stone ghats.",
                26.7922, 82.1998, "Oct - Mar", 1300, 450, 350, 100, List.of(
                    new AttrSeed("Shri Ram Janmabhoomi Temple", "Spiritual", "Intricately carved Nagara sandstone temple complex.", 26.7956, 82.1944, 0, 2.5, "MORNING"),
                    new AttrSeed("Ram Ki Paidi Ghats", "Nature", "Stepped riverfront canal promenade shimmering with evening lights.", 26.8130, 82.2036, 0, 1.5, "EVENING"),
                    new AttrSeed("Hanuman Garhi", "Spiritual", "Historic hilltop fortress shrine overlooking the temple town.", 26.7966, 82.2016, 0, 1.5, "AFTERNOON")
                )),

            // 27. Uttarakhand (STATE)
            new DestSeed("Rishikesh", "Uttarakhand", "STATE", "Rishikesh", "SPIRITUAL",
                "Yoga capital cradled in the Shivalik foothills where the emerald Ganges flows past suspension bridges.",
                30.0869, 78.2676, "Sep - Apr", 1500, 550, 450, 200, List.of(
                    new AttrSeed("Triveni Ghat", "Spiritual", "Sacred confluence ghat celebrated for serene dusk lamp offerings.", 30.1046, 78.2974, 0, 1.5, "EVENING"),
                    new AttrSeed("Ram Jhula & Swarg Ashram", "Spiritual", "Pedestrian bridge linking quiet ashram paths and riverside steps.", 30.1235, 78.3144, 0, 2.5, "MORNING"),
                    new AttrSeed("Shivpuri River Trail", "Adventure", "Emerald river bend popular for rafting and forest walks.", 30.1380, 78.3860, 0, 3.0, "AFTERNOON")
                )),
            new DestSeed("Nainital", "Uttarakhand", "STATE", "Nainital", "MOUNTAIN",
                "Charming Kumaon lake town nestled around a pear-shaped volcanic lake surrounded by oak ridges.",
                29.3919, 79.4542, "Mar - Jun, Oct - Dec", 1800, 600, 550, 200, List.of(
                    new AttrSeed("Naini Lake & Mall Road", "Nature", "Calm mountain lake edged by lively evening promenades.", 29.3803, 79.4636, 200, 2.0, "EVENING"),
                    new AttrSeed("Snow View Point", "Mountain", "Ridge viewpoint accessed by cable car gazing at Nanda Devi peaks.", 29.3965, 79.4609, 150, 2.0, "MORNING"),
                    new AttrSeed("Bhimtal Lake", "Nature", "Larger tranquil sister lake featuring an island aquarium.", 29.3446, 79.5633, 50, 2.0, "AFTERNOON")
                )),

            // 28. West Bengal (STATE)
            new DestSeed("Darjeeling", "West Bengal", "STATE", "Darjeeling", "MOUNTAIN",
                "Queen of the Hills famous for aromatic tea terraces, sunrise over Kanchenjunga, and heritage steam train.",
                27.0410, 88.2663, "Mar - May, Oct - Dec", 1800, 650, 550, 250, List.of(
                    new AttrSeed("Tiger Hill Sunrise", "Mountain", "Iconic dawn ridge catching pink light across Kanchenjunga and Everest.", 26.9964, 88.2837, 50, 2.0, "MORNING"),
                    new AttrSeed("Batasia Loop", "Heritage", "Spiral mountain railway garden honoring Gorkha soldiers.", 27.0169, 88.2479, 20, 1.5, "AFTERNOON"),
                    new AttrSeed("Happy Valley Tea Estate", "Nature", "Steep emerald tea garden walking tour and tasting room.", 27.0469, 88.2528, 100, 2.0, "EVENING")
                )),
            new DestSeed("Kolkata", "West Bengal", "STATE", "Kolkata", "HERITAGE",
                "Cultural capital known for marble monuments, historic trams, river ghats, and literary coffeehouses.",
                22.5726, 88.3639, "Oct - Mar", 1700, 600, 400, 200, List.of(
                    new AttrSeed("Victoria Memorial", "Heritage", "Iconic white-marble dome surrounded by manicured pools and galleries.", 22.5448, 88.3426, 50, 2.5, "MORNING"),
                    new AttrSeed("Howrah Bridge & Prinsep Ghat", "Heritage", "Cantilever river icon and pillared colonial sunset pavilion.", 22.5851, 88.3468, 0, 2.0, "EVENING"),
                    new AttrSeed("Indian Museum", "Heritage", "Oldest museum in India housing fossils, art, and ancient sculpture.", 22.5579, 88.3511, 50, 2.0, "AFTERNOON")
                )),

            // 29. Andaman and Nicobar Islands (UT)
            new DestSeed("Port Blair & Havelock", "Andaman and Nicobar Islands", "UT", "Sri Vijaya Puram", "BEACH",
                "Tropical emerald archipelago boasting powdery coral beaches, turquoise lagoons, and historic island landmarks.",
                11.6234, 92.7265, "Nov - May", 2600, 850, 800, 350, List.of(
                    new AttrSeed("Radhanagar Beach", "Beach", "Silky white-sand cove framed by rainforest and clear turquoise surf.", 11.9844, 92.9508, 0, 3.0, "EVENING"),
                    new AttrSeed("Cellular Jail Memorial", "Heritage", "National memorial honoring freedom fighters with quiet museum wings.", 11.6742, 92.7478, 30, 2.0, "MORNING"),
                    new AttrSeed("Elephant Beach Coral Reef", "Adventure", "Shallow coral lagoon celebrated for guided snorkeling walks.", 12.0124, 92.9482, 0, 2.5, "AFTERNOON")
                )),
            new DestSeed("Neil Island (Shaheed Dweep)", "Andaman and Nicobar Islands", "UT", "Neil Island", "BEACH",
                "Laid-back coral island ideal for cycling between natural rock bridges and calm tidal pools.",
                11.8323, 93.0419, "Nov - May", 2300, 750, 600, 200, List.of(
                    new AttrSeed("Natural Bridge (Howrah Bridge)", "Nature", "Sculpted coral rock arch exposed during serene low tide.", 11.8324, 93.0308, 0, 1.5, "MORNING"),
                    new AttrSeed("Bharatpur Beach", "Beach", "Gentle turquoise bay lined with glass-bottom boat rides.", 11.8419, 93.0462, 0, 2.5, "AFTERNOON")
                )),

            // 30. Chandigarh (UT)
            new DestSeed("Chandigarh", "Chandigarh", "UT", "Chandigarh", "NATURE",
                "India's planned modernist city combining serene lakes, sculptural gardens, and Shivalik foothill backdrops.",
                30.7333, 76.7794, "Oct - Mar", 1700, 650, 450, 150, List.of(
                    new AttrSeed("Rock Garden", "Heritage", "Whimsical sculpture courtyard crafted entirely from recycled urban materials.", 30.7525, 76.8101, 30, 2.0, "MORNING"),
                    new AttrSeed("Sukhna Lake", "Nature", "Calm foothill reservoir ideal for peaceful sunset promenades.", 30.7421, 76.8188, 0, 2.0, "EVENING"),
                    new AttrSeed("Zakir Hussain Rose Garden", "Nature", "Botanical sanctuary showcasing hundreds of fragrant rose varieties.", 30.7466, 76.7819, 0, 1.5, "AFTERNOON")
                )),
            new DestSeed("Capitol Complex", "Chandigarh", "UT", "Chandigarh", "HERITAGE",
                "UNESCO modernist architectural ensemble featuring monumental concrete geometry and the Open Hand symbol.",
                30.7590, 76.8050, "Oct - Mar", 1600, 600, 400, 100, List.of(
                    new AttrSeed("Open Hand Monument", "Heritage", "Iconic rotating metallic sculpture symbolizing peace and open exchange.", 30.7592, 76.8075, 0, 1.5, "MORNING"),
                    new AttrSeed("Government Museum & Art Gallery", "Heritage", "Curated collection of Gandhara sculptures and miniature paintings.", 30.7495, 76.7873, 20, 2.0, "AFTERNOON")
                )),

            // 31. Dadra and Nagar Haveli and Daman and Diu (UT)
            new DestSeed("Diu", "Dadra and Nagar Haveli and Daman and Diu", "UT", "Diu", "BEACH",
                "Breezy coastal island town shaped by whitewashed sea forts, palm groves, and quiet golden bays.",
                20.7144, 70.9874, "Oct - Mar", 1800, 650, 500, 200, List.of(
                    new AttrSeed("Diu Fort", "Heritage", "Vast Arabian Sea stone citadel wrapped by cannon bastions and moat.", 20.7141, 70.9964, 0, 2.0, "MORNING"),
                    new AttrSeed("Nagoa Beach", "Beach", "Horseshoe sandy cove fringed with graceful hoka palms.", 20.7069, 70.9234, 0, 2.5, "EVENING"),
                    new AttrSeed("St. Paul's Church Diu", "Heritage", "Baroque pearl-white church praised for intricate carved woodwork.", 20.7149, 70.9901, 0, 1.0, "AFTERNOON")
                )),
            new DestSeed("Silvassa & Daman", "Dadra and Nagar Haveli and Daman and Diu", "UT", "Silvassa", "NATURE",
                "Verdant riverfront getaway offering tribal museums, lion safari parks, and colonial coastal forts.",
                20.2763, 73.0083, "Oct - Mar", 1500, 550, 500, 150, List.of(
                    new AttrSeed("Dudhni Lake", "Nature", "Tranquil green reservoir nestled among Sahyadri foothills.", 20.1741, 73.1128, 50, 2.5, "MORNING"),
                    new AttrSeed("Moti Daman Fort", "Heritage", "Walled riverside heritage complex containing old cathedral towers.", 20.4090, 72.8330, 0, 2.0, "AFTERNOON")
                )),

            // 32. Delhi (UT)
            new DestSeed("Old & New Delhi", "Delhi", "UT", "New Delhi", "HERITAGE",
                "Timeless capital where sandstone Mughal empires meet wide tree-lined avenues, stepwells, and lively markets.",
                28.6139, 77.2090, "Oct - Mar", 2000, 700, 500, 250, List.of(
                    new AttrSeed("Red Fort (Lal Qila)", "Heritage", "Grand UNESCO red-sandstone citadel anchoring Old Delhi.", 28.6562, 77.2410, 50, 2.5, "MORNING"),
                    new AttrSeed("Humayun's Tomb", "Heritage", "Symmetric Persian-style garden mausoleum built in sandstone and marble.", 28.5933, 77.2507, 40, 2.0, "AFTERNOON"),
                    new AttrSeed("India Gate & Kartavya Path", "Heritage", "Ceremonial promenade and war memorial glowing softly at dusk.", 28.6129, 77.2295, 0, 1.5, "EVENING")
                )),
            new DestSeed("Qutub & Mehrauli", "Delhi", "UT", "New Delhi", "HERITAGE",
                "Historic southern ridge layered with towering sandstone minarets, lush ruins, and calm heritage parks.",
                28.5245, 77.1855, "Oct - Mar", 1900, 650, 450, 200, List.of(
                    new AttrSeed("Qutub Minar", "Heritage", "World's tallest brick minaret encircled by exquisitely carved arches.", 28.5245, 77.1855, 40, 2.0, "MORNING"),
                    new AttrSeed("Lodhi Garden", "Nature", "Serene 90-acre park weaving medieval stone domes into shaded lawns.", 28.5931, 77.2197, 0, 2.0, "EVENING")
                )),

            // 33. Jammu and Kashmir (UT)
            new DestSeed("Srinagar", "Jammu and Kashmir", "UT", "Srinagar", "MOUNTAIN",
                "Paradise valley celebrated for mirror-like Dal Lake shikaras, terraced Mughal gardens, and saffron air.",
                34.0837, 74.7973, "Apr - Oct", 2100, 750, 650, 250, List.of(
                    new AttrSeed("Dal Lake Shikara Ride", "Nature", "Glide past floating lotus gardens and carved cedar houseboats.", 34.1117, 74.8683, 400, 2.5, "MORNING"),
                    new AttrSeed("Shalimar Bagh", "Heritage", "Terraced Mughal royal garden fed by sparkling mountain springs.", 34.1492, 74.8726, 30, 1.5, "AFTERNOON"),
                    new AttrSeed("Shankaracharya Temple", "Spiritual", "Hilltop stone shrine revealing sweeping panoramas across Srinagar.", 34.0793, 74.8442, 0, 1.5, "EVENING")
                )),
            new DestSeed("Gulmarg & Pahalgam", "Jammu and Kashmir", "UT", "Gulmarg", "MOUNTAIN",
                "High-altitude alpine meadows framed by fragrant pine forests, glacial streams, and snowy peaks.",
                34.0484, 74.3805, "Apr - Jun, Dec - Feb", 2400, 800, 800, 400, List.of(
                    new AttrSeed("Gulmarg Gondola Viewpoint", "Adventure", "Scenic cable car ascending high above meadows to Apharwat ridge.", 34.0422, 74.3812, 740, 3.0, "MORNING"),
                    new AttrSeed("Betaab Valley Pahalgam", "Nature", "Emerald snow-fed river valley flanked by soaring deodar mountains.", 34.0273, 75.3446, 100, 2.5, "AFTERNOON")
                )),

            // 34. Ladakh (UT)
            new DestSeed("Leh & Pangong", "Ladakh", "UT", "Leh", "MOUNTAIN",
                "High-altitude cold desert kingdom defined by whitewashed cliff monasteries, rugged passes, and shifting cobalt lakes.",
                34.1526, 77.5771, "May - Sep", 2200, 750, 1000, 250, List.of(
                    new AttrSeed("Pangong Tso Lake", "Nature", "High-altitude endorheic lake shifting from turquoise to deep sapphire.", 33.7595, 78.6674, 0, 3.5, "MORNING"),
                    new AttrSeed("Thiksey Monastery", "Spiritual", "Twelve-story hilltop Tibetan gompa overlooking the Indus valley.", 34.0561, 77.6669, 50, 2.0, "AFTERNOON"),
                    new AttrSeed("Shanti Stupa Leh", "Spiritual", "Bright white hilltop dome catching glowing dusk rays over Leh town.", 34.1743, 77.5750, 0, 1.5, "EVENING")
                )),
            new DestSeed("Nubra Valley", "Ladakh", "UT", "Diskit", "ADVENTURE",
                "Dramatic northern desert valley reached via Khardung La, uniting white dunes, orchards, and cliff monasteries.",
                34.5422, 77.5553, "May - Sep", 2200, 750, 1050, 200, List.of(
                    new AttrSeed("Hunder Sand Dunes", "Nature", "Surreal high-altitude cold desert dunes ringed by snowy peaks.", 34.5784, 77.4820, 0, 2.5, "EVENING"),
                    new AttrSeed("Diskit Monastery", "Spiritual", "Oldest Nubra monastery crowned by towering Maitreya Buddha statue.", 34.5420, 77.5550, 40, 2.0, "MORNING")
                )),

            // 35. Lakshadweep (UT)
            new DestSeed("Agatti & Bangaram", "Lakshadweep", "UT", "Agatti", "BEACH",
                "Pristine coral atolls suspended in crystal-clear emerald lagoons teeming with marine biodiversity.",
                10.8580, 72.1943, "Oct - Apr", 3000, 900, 700, 300, List.of(
                    new AttrSeed("Agatti Lagoon", "Beach", "Shallow neon-blue coral lagoon calm for kayaking and reef watching.", 10.8580, 72.1943, 0, 3.0, "MORNING"),
                    new AttrSeed("Bangaram Coral Atoll", "Nature", "Uninhabited palm-ringed teardrop islet famed for glowing waves.", 10.9383, 72.2889, 0, 3.0, "AFTERNOON")
                )),
            new DestSeed("Kavaratti", "Lakshadweep", "UT", "Kavaratti", "BEACH",
                "Tranquil island capital shaded by coconut groves and fronted by calm turquoise reef waters.",
                10.5667, 72.6420, "Oct - Apr", 2800, 850, 650, 250, List.of(
                    new AttrSeed("Kavaratti Marine Aquarium", "Nature", "Educational marine gallery displaying colorful local coral life.", 10.5625, 72.6369, 30, 1.5, "MORNING"),
                    new AttrSeed("Kavaratti Lagoon Beach", "Beach", "Quiet sandy cove perfect for late afternoon ocean breezes.", 10.5712, 72.6382, 0, 2.5, "EVENING")
                )),

            // 36. Puducherry (UT)
            new DestSeed("White Town (Puducherry)", "Puducherry", "UT", "Puducherry", "HERITAGE",
                "Sunlit coastal quarter blending mustard-yellow French villas, bougainvillea alleys, and calm sea promenades.",
                11.9416, 79.8083, "Oct - Mar", 1900, 700, 450, 150, List.of(
                    new AttrSeed("Promenade Beach (Rock Beach)", "Beach", "Car-free seafront boulevard dotted with statues and breezy benches.", 11.9338, 79.8358, 0, 2.0, "EVENING"),
                    new AttrSeed("Sri Aurobindo Ashram", "Spiritual", "Peaceful flower-filled courtyard dedicated to quiet contemplation.", 11.9370, 79.8342, 0, 1.5, "MORNING"),
                    new AttrSeed("French Quarter Heritage Walk", "Heritage", "Photogenic lanes lined with colonial doorways and indie bakeries.", 11.9315, 79.8330, 0, 2.0, "AFTERNOON")
                )),
            new DestSeed("Auroville & Paradise Beach", "Puducherry", "UT", "Auroville", "NATURE",
                "Serene coastal sanctuary pairing sustainable living spaces with quiet mangrove-backed sands.",
                12.0070, 79.8106, "Oct - Mar", 1800, 650, 500, 150, List.of(
                    new AttrSeed("Matrimandir Viewing Point", "Spiritual", "Peaceful shaded walkway revealing the iconic golden dome.", 12.0067, 79.8105, 0, 2.0, "MORNING"),
                    new AttrSeed("Paradise Beach Backwater", "Beach", "Golden sand spit accessed via tranquil mangrove boat crossing.", 11.8758, 79.8211, 50, 2.5, "AFTERNOON")
                ))
        );
    }
}

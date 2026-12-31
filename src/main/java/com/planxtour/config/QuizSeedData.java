package com.planxtour.config;

import java.util.List;
import java.util.Map;

/**
 * Destination-specific guide certification quizzes (12 questions per destination,
 * 80% minimum passing score = 10/12 correct).
 */
public final class QuizSeedData {

    private QuizSeedData() {}

    public record QSeed(String q, String a, String b, String c, String d, String correct) {}

    public static Map<String, List<QSeed>> quizzesByDestinationName() {
        return Map.of(
            "Jaipur", List.of(
                new QSeed("Who founded the planned city of Jaipur in 1727?", "Maharaja Sawai Jai Singh II", "Rana Pratap", "Akbar", "Man Singh I", "A"),
                new QSeed("Which architect designed Jaipur using Vastu Shastra principles?", "Vidyadhar Bhattacharya", "Ustad Ahmad Lahori", "Edwin Lutyens", "Le Corbusier", "A"),
                new QSeed("Why is Jaipur popularly known as the Pink City?", "Natural pink sandstone", "Terracotta pink paint applied for the 1876 royal visit", "Pink lotus lakes", "Pink marble domes", "B"),
                new QSeed("How many small windows (jharokhas) famously adorn Hawa Mahal?", "365", "501", "953", "108", "C"),
                new QSeed("Which lake lies directly below Amber Fort?", "Lake Pichola", "Maota Lake", "Ana Sagar", "Sambhar Lake", "B"),
                new QSeed("What is the UNESCO-listed Jantar Mantar in Jaipur?", "Royal garden", "Astronomical observatory", "Stepwell fortress", "Textile bazaar", "B"),
                new QSeed("Which fort offers the most famous panoramic sunset view over Jaipur city?", "Jaigarh Fort", "Nahargarh Fort", "Chittorgarh Fort", "Mehrangarh Fort", "B"),
                new QSeed("Which ancient cannon is housed at Jaigarh Fort?", "Jaivana Cannon", "Zamzama", "Kila Shikari", "Surya Top", "A"),
                new QSeed("Which royal residence inside the City Palace complex showcases Peacock Gate?", "Pritam Niwas Chowk", "Sheesh Mahal", "Hawa Mahal", "Rambagh Palace", "A"),
                new QSeed("What is the ideal visiting season for comfortable sightseeing in Jaipur?", "May to July", "October to March", "July to August", "April to June", "B"),
                new QSeed("Which famous stepwell is situated near Amber Fort?", "Chand Baori", "Panna Meena Ka Kund", "Rani ki Vav", "Agrasen ki Baoli", "B"),
                new QSeed("Which traditional craft is Jaipur especially renowned for in Johari Bazaar?", "Blue pottery and Kundan jewelry", "Pashmina weaving", "Tanjore painting", "Coir mats", "A")
            ),
            "Udaipur", List.of(
                new QSeed("Who founded Udaipur as the capital of Mewar in 1559?", "Maharana Udai Singh II", "Maharana Pratap", "Sawai Jai Singh", "Rana Kumbha", "A"),
                new QSeed("Which iconic lake borders Udaipur's City Palace?", "Fateh Sagar", "Lake Pichola", "Pushkar Lake", "Nakki Lake", "B"),
                new QSeed("Which mountain range surrounds Udaipur?", "Satpura", "Aravalli", "Vindhya", "Nilgiri", "B"),
                new QSeed("What is the literal meaning of Saheliyon-ki-Bari?", "Garden of the Maidens", "Lake of Pearls", "Palace of Winds", "Hall of Mirrors", "A"),
                new QSeed("Which palace stands on Jag Niwas island in Lake Pichola?", "Lake Palace", "Hawa Mahal", "Umaid Bhawan", "Jal Mahal", "A"),
                new QSeed("Which hilltop monsoon palace overlooks Udaipur?", "Sajjangarh Palace", "Kumbhalgarh Fort", "Chittorgarh Palace", "Taragarh Fort", "A"),
                new QSeed("Which temple near City Palace is dedicated to Lord Vishnu and built in 1651?", "Jagdish Temple", "Eklingji Temple", "Karni Mata Temple", "Dilwara Temple", "A"),
                new QSeed("Which UNESCO-era massive fort wall is a popular day excursion north of Udaipur?", "Kumbhalgarh Fort", "Gwalior Fort", "Golconda Fort", "Agra Fort", "A"),
                new QSeed("What art form is Udaipur's traditional painting school celebrated for?", "Mewar miniature paintings", "Warli art", "Madhubani", "Pattachitra", "A"),
                new QSeed("Which cultural museum beside Gangaur Ghat hosts evening folk dance shows?", "Bagore Ki Haveli", "Albert Hall", "City Museum", "Mehrangarh Museum", "A"),
                new QSeed("Which lake in Udaipur houses the Udaipur Solar Observatory?", "Fateh Sagar Lake", "Jaisamand Lake", "Udaisagar Lake", "Rajsamand Lake", "A"),
                new QSeed("What is the best time of year for pleasant boat rides and heritage walks in Udaipur?", "May - June", "October - March", "July", "Late April", "B")
            ),
            "Agra", List.of(
                new QSeed("Which river flows along the northern edge of the Taj Mahal?", "Ganges", "Yamuna", "Gomti", "Chambal", "B"),
                new QSeed("Who commissioned the Taj Mahal in memory of Mumtaz Mahal?", "Akbar", "Jahangir", "Shah Jahan", "Aurangzeb", "C"),
                new QSeed("What is the primary white stone used to clad the Taj Mahal?", "Makrana marble", "Italian granite", "Pink limestone", "Soapstone", "A"),
                new QSeed("In which year was the Taj Mahal designated a UNESCO World Heritage Site?", "1972", "1983", "1991", "2000", "B"),
                new QSeed("Which Mughal emperor began constructing Agra Fort in red sandstone?", "Babur", "Akbar", "Humayun", "Bahadur Shah", "B"),
                new QSeed("Which garden lies directly across the Yamuna offering sunset views of the Taj?", "Shalimar Bagh", "Mehtab Bagh", "Lodhi Garden", "Nishat Bagh", "B"),
                new QSeed("Which mausoleum in Agra is nicknamed the 'Baby Taj'?", "Tomb of Itimad-ud-Daulah", "Sikandra", "Humayun's Tomb", "Bibi Ka Maqbara", "A"),
                new QSeed("Which historic deserted red-sandstone capital lies ~37 km west of Agra?", "Fatehpur Sikri", "Mandu", "Orchha", "Jhansi", "A"),
                new QSeed("What intricate floral marble inlay technique decorates the Taj Mahal?", "Pietra dura", "Fresco secco", "Relief stucco", "Terrazzo", "A"),
                new QSeed("On which weekly day is the Taj Mahal closed to general visitors?", "Monday", "Wednesday", "Friday", "Sunday", "C"),
                new QSeed("Where is Emperor Akbar's grand tomb located near Agra?", "Sikandra", "Bhopal", "Mathura", "Gwalior", "A"),
                new QSeed("Which local sweet is Agra especially famous for?", "Petha", "Rasgulla", "Mysore Pak", "Ghevar", "A")
            ),
            "Alleppey (Alappuzha)", List.of(
                new QSeed("Which grand lagoon forms the heart of Alleppey's backwater network?", "Vembanad Lake", "Chilika Lake", "Pulicat Lake", "Loktak Lake", "A"),
                new QSeed("What are traditional Kerala wooden houseboats locally called?", "Kettuvallam", "Shikara", "Catamaran", "Dhow", "A"),
                new QSeed("What historic moniker is commonly given to Alappuzha?", "Venice of the East", "Pink City", "City of Joy", "Manchester of India", "A"),
                new QSeed("Which famous annual snake boat race takes place on Punnamada Lake?", "Nehru Trophy Boat Race", "Kambala", "Vallam Kettu", "Malabar Regatta", "A"),
                new QSeed("Which agricultural region near Alleppey is known for farming below sea level?", "Kuttanad", "Wayanad", "Palakkad", "Idukki", "A"),
                new QSeed("When was the historic Alappuzha Lighthouse originally built?", "1862", "1920", "1750", "1947", "A"),
                new QSeed("Which serene island on Vembanad Lake is famed for migratory birds?", "Pathiramanal Island", "Elephanta Island", "Majuli Island", "Rameswaram", "A"),
                new QSeed("Which spice-rich cuisine staple is typically served on a banana leaf in Kerala?", "Sadya", "Thukpa", "Dal Baati", "Poha", "A"),
                new QSeed("Which traditional craft fiber is Alappuzha historically famous for exporting?", "Coir", "Silk", "Jute", "Wool", "A"),
                new QSeed("What is the most pleasant tourist season to visit Alleppey?", "November to February", "April to May", "June to July", "August peak monsoon", "A"),
                new QSeed("Which eco-friendly principle should guides emphasize on backwater tours?", "Avoid throwing plastics into canals", "Feed wild birds snacks", "Play loud horns near wetlands", "Disturb nesting reeds", "A"),
                new QSeed("Which major port city lies approximately 55 km north of Alappuzha?", "Kochi", "Madurai", "Coimbatore", "Mangaluru", "A")
            ),
            "Varanasi", List.of(
                new QSeed("Along which sacred river do Varanasi's historic ghats stretch?", "Yamuna", "Ganga", "Saraswati", "Godavari", "B"),
                new QSeed("Which ghat is most famous for the grand nightly Ganga Aarti?", "Dashashwamedh Ghat", "Assi Ghat", "Manikarnika Ghat", "Panchganga Ghat", "A"),
                new QSeed("Which nearby Buddhist site is where Buddha gave his first sermon?", "Sarnath", "Bodh Gaya", "Kushinagar", "Lumbini", "A"),
                new QSeed("What famous handloom textile is Varanasi renowned for?", "Banarasi silk brocade", "Ikat cotton", "Kanjeevaram", "Tussar khadi", "A"),
                new QSeed("Which ancient university founded by Madan Mohan Malaviya is in Varanasi?", "Banaras Hindu University (BHU)", "Aligarh University", "Nalanda", "Takshashila", "A"),
                new QSeed("Which iconic fort sits on the eastern bank opposite the main ghats?", "Ramnagar Fort", "Chunar Fort", "Allahabad Fort", "Jaunpur Fort", "A"),
                new QSeed("What is the traditional name of the central sacred city area of Varanasi?", "Kashi", "Prayag", "Indraprastha", "Ujjayini", "A"),
                new QSeed("Which Mauryan pillar capital found at Sarnath became India's National Emblem?", "Lion Capital of Ashoka", "Bull Capital", "Elephant Capital", "Chakra Pillar", "A"),
                new QSeed("Which ghat is widely popular for peaceful sunrise yoga and morning boats?", "Assi Ghat", "Haridwar Ghat", "Ram Ghat", "Triveni Ghat", "A"),
                new QSeed("Which classical wind instrument maestro brought global fame to Varanasi?", "Ustad Bismillah Khan", "Pandit Hariprasad", "Zakir Hussain", "Amjad Ali Khan", "A"),
                new QSeed("What is the most comfortable season for walking tours along the ghats?", "October to March", "May to June", "Peak July heat", "April", "A"),
                new QSeed("What respectful etiquette should guides brief tourists on before visiting ghats?", "Dress modestly and ask before photographing rituals", "Wear shoes inside sanctums", "Ignore signage", "Block Aarti pathways", "A")
            ),
            "North Goa", List.of(
                new QSeed("Which 17th-century Portuguese fort overlooks the mouth of the Mandovi river?", "Fort Aguada", "Chapora Fort", "Terekhol Fort", "Reis Magos", "A"),
                new QSeed("What is the capital city of Goa?", "Vasco da Gama", "Margao", "Panaji", "Mapusa", "C"),
                new QSeed("Which heritage Latin Quarter in Panaji is noted for pastel Indo-Portuguese homes?", "Fontainhas", "Anjuna", "Arpora", "Calangute", "A"),
                new QSeed("Which UNESCO church complex preserves the Basilica of Bom Jesus?", "Old Goa (Velha Goa)", "Baga", "Ponda", "Pernem", "A"),
                new QSeed("Which sea borders Goa along its western coastline?", "Bay of Bengal", "Arabian Sea", "Laccadive Sea", "Andaman Sea", "B"),
                new QSeed("Which bustling Friday market town is famous in North Goa?", "Mapusa", "Canacona", "Quepem", "Sanguem", "A"),
                new QSeed("Which fort in Bardez gained wide popularity for panoramic Vagator beach views?", "Chapora Fort", "Cabo de Rama", "Betul Fort", "Corjuem", "A"),
                new QSeed("Which major language besides English and Hindi is widely spoken in Goa?", "Konkani", "Gujarati", "Malayalam", "Odia", "A"),
                new QSeed("What is the peak pleasant travel season for Goa's beaches?", "November to February", "June to August", "May", "July", "A"),
                new QSeed("Which coastal safety guidance should responsible local guides share?", "Follow lifeguard flags and avoid swimming in rip currents", "Ignore red flags", "Swim alone at midnight", "Leave glass bottles on sand", "A"),
                new QSeed("Which river divides central Panaji from the northern coast?", "Mandovi River", "Kaveri", "Narmada", "Krishna", "A"),
                new QSeed("What traditional Goan dish features tangy coconut-based fish curry?", "Goan Fish Curry", "Rogan Josh", "Undhiyu", "Litti Chokha", "A")
            ),
            "Leh & Pangong", List.of(
                new QSeed("At approximately what altitude does Leh town sit above sea level?", "1,500 m", "3,500 m", "5,800 m", "800 m", "B"),
                new QSeed("Why should guides always recommend 24-48 hours of acclimatization in Leh?", "High altitude thin oxygen prevents AMS", "Heavy rainfall", "Dense forest fog", "Tidal flooding", "A"),
                new QSeed("Which dramatic high-altitude lake changes hues between turquoise and deep blue?", "Pangong Tso", "Dal Lake", "Wular Lake", "Chilika Lake", "A"),
                new QSeed("Which major river flows through the valley of Leh?", "Indus River", "Brahmaputra", "Sutlej", "Beas", "A"),
                new QSeed("Which twelve-story gompa resembles the Potala Palace of Lhasa?", "Thiksey Monastery", "Hemis", "Lamayuru", "Alchi", "A"),
                new QSeed("Which mountain pass links Leh to the Nubra Valley?", "Khardung La", "Rohtang Pass", "Zoji La", "Nathu La", "A"),
                new QSeed("What is the white peace monument perched on a ridge above Leh?", "Shanti Stupa", "Sanchi Stupa", "Dhamek Stupa", "Amaravati Stupa", "A"),
                new QSeed("Which valley south-east of Leh features Tso Moriri lake?", "Changthang", "Spiti", "Kullu", "Kangra", "A"),
                new QSeed("What is the prime summer season when high mountain passes open in Ladakh?", "May to September", "January to February", "December", "March peak snow", "A"),
                new QSeed("Which eco-friendly guideline is vital around Ladakh's fragile ecosystems?", "Carry reusable bottles and take all trash back", "Burn plastics by lakes", "Drive off-road on meadows", "Disturb marmots", "A"),
                new QSeed("What warm steamed Tibetan-Ladakhi noodle soup is popular in Leh?", "Thukpa", "Sambar", "Dhokla", "Payasam", "A"),
                new QSeed("Which monastery hosts the largest annual Hemis festival?", "Hemis Monastery", "Shey Palace", "Basgo", "Spituk", "A")
            ),
            "Hampi", List.of(
                new QSeed("Hampi served as the glorious capital of which medieval empire?", "Vijayanagara Empire", "Chola Empire", "Maurya Empire", "Gupta Empire", "A"),
                new QSeed("Which river winds through the rocky boulder landscape of Hampi?", "Tungabhadra", "Godavari", "Kaveri", "Pennar", "A"),
                new QSeed("Which Hampi temple features the iconic carved Stone Chariot?", "Vittala Temple", "Virupaksha Temple", "Hazara Rama", "Lotus Mahal", "A"),
                new QSeed("What musical architectural wonder is located inside Vittala Temple?", "Resonant stone pillars", "Bronze pipe organ", "Water bells", "Echo dome", "A"),
                new QSeed("Which hill in Hampi is most celebrated for panoramic sunrise and sunset vistas?", "Matanga Hill", "Chamundi Hill", "Nandi Hills", "Savana Durga", "A"),
                new QSeed("Which royal enclosure structure displays Indo-Islamic arched symmetry?", "Lotus Mahal", "Stone Chariot", "Stepped Tank", "Elephant Stables", "A"),
                new QSeed("In which Indian state is Hampi situated?", "Karnataka", "Tamil Nadu", "Telangana", "Andhra Pradesh", "A"),
                new QSeed("Which ancient active temple at Hampi has functioned continuously for centuries?", "Virupaksha Temple", "Konark Sun Temple", "Brihadeeswarar", "Khajuraho", "A"),
                new QSeed("What UNESCO status does the Group of Monuments at Hampi hold?", "World Heritage Site", "Biosphere Reserve", "Ramsar Wetland", "Geopark", "A"),
                new QSeed("What is the most comfortable season for exploring Hampi's open ruins?", "October to February", "April to May", "Peak June heat", "Mid-August", "A"),
                new QSeed("Which traditional round reed boat is used to cross the Tungabhadra river?", "Coracle", "Houseboat", "Shikara", "Gondola", "A"),
                new QSeed("Which modern town provides the nearest major railway station to Hampi?", "Hosapete (Hospet)", "Hubballi", "Ballari", "Belagavi", "A")
            )
        );
    }
}

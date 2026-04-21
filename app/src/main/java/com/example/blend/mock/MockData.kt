package com.example.blend.mock

data class MockTrack(
    val id: String,
    val trackName: String,
    val artistName: String,
    val albumName: String,
    val albumArtUrl: String,
    val genre: String
)

object MockData {
    val tracks = listOf(
        MockTrack("1", "Kesariya", "Arijit Singh", "Brahmastra", "https://picsum.photos/300/300?random=1", "bollywood"),
        MockTrack("2", "Raabta", "Pritam", "Agent Vinod", "https://picsum.photos/300/300?random=2", "bollywood"),
        MockTrack("3", "Cold/Mess", "Prateek Kuhad", "cold/mess", "https://picsum.photos/300/300?random=3", "indie"),
        MockTrack("4", "Starboy", "The Weeknd", "Starboy", "https://picsum.photos/300/300?random=4", "hip-hop"),
        MockTrack("5", "God's Plan", "Drake", "Scorpion", "https://picsum.photos/300/300?random=5", "hip-hop"),
        MockTrack("6", "Creepin", "Metro Boomin", "Heroes & Villains", "https://picsum.photos/300/300?random=6", "hip-hop"),
        MockTrack("7", "Nanchaku", "Seedhe Maut", "Lunch Break", "https://picsum.photos/300/300?random=7", "desi hip-hop"),
        MockTrack("8", "The Less I Know The Better", "Tame Impala", "Currents", "https://picsum.photos/300/300?random=8", "indie"),
        MockTrack("9", "Closer", "The Chainsmokers", "Collage", "https://picsum.photos/300/300?random=9", "indie"),
        MockTrack("10", "Habibi", "ISHA", "Habibi", "https://picsum.photos/300/300?random=10", "indie"),
        MockTrack("11", "Attention", "Charlie Puth", "Voicenotes", "https://picsum.photos/300/300?random=11", "pop"),
        MockTrack("12", "Levitating", "Dua Lipa", "Future Nostalgia", "https://picsum.photos/300/300?random=12", "pop"),
        MockTrack("13", "Red", "Nicholas Galitzine", "Purple Hearts", "https://picsum.photos/300/300?random=13", "r&b"),
        MockTrack("14", "Dreams", "Fleetwood Mac", "Rumours", "https://picsum.photos/300/300?random=14", "rock"),
        MockTrack("15", "Crazy Train", "Ozzy Osbourne", "Blizzard of Ozz", "https://picsum.photos/300/300?random=15", "rock"),
        MockTrack("16", "Bam Bam", "Dank Rishu", "Bam Bam", "https://picsum.photos/300/300?random=16", "desi hip-hop"),
        MockTrack("17", "Genda Phool", "Badshah", "Genda Phool", "https://picsum.photos/300/300?random=17", "desi hip-hop"),
        MockTrack("18", "Brown Rang", "Honey Singh", "International Villager", "https://picsum.photos/300/300?random=18", "desi hip-hop"),
        MockTrack("19", "Blinding Lights", "The Weeknd", "After Hours", "https://picsum.photos/300/300?random=19", "pop"),
        MockTrack("20", "After Dark", "Mr.Kitty", "Time", "https://picsum.photos/300/300?random=20", "indie"),
        MockTrack("21", "Believer", "Imagine Dragons", "Evolve", "https://picsum.photos/300/300?random=21", "rock"),
        MockTrack("22", "Excuses", "AP Dhillon", "Excuses", "https://picsum.photos/300/300?random=22", "bollywood"),
        MockTrack("23", "Pasoori", "Ali Sethi", "Pasoori", "https://picsum.photos/300/300?random=23", "indie"),
        MockTrack("24", "Sapphire", "Arijit Singh", "Sapphire", "https://picsum.photos/300/300?random=24", "bollywood"),
        MockTrack("25", "Night Changes", "One Direction", "FOUR", "https://picsum.photos/300/300?random=25", "pop"),
        MockTrack("26", "Husn", "Anuv Jain", "Husn", "https://picsum.photos/300/300?random=26", "indie"),
        MockTrack("27", "Insane", "AP Dhillon", "Insane", "https://picsum.photos/300/300?random=27", "hip-hop"),
        MockTrack("28", "Tere Pyaar Mein", "Pritam", "Tu Jhoothi Main Makkaar", "https://picsum.photos/300/300?random=28", "bollywood"),
        MockTrack("29", "I Like Me Better", "Lauv", "I met you when I was 18.", "https://picsum.photos/300/300?random=29", "pop"),
        MockTrack("30", "Popular", "The Weeknd", "The Idol", "https://picsum.photos/300/300?random=30", "hip-hop")
    )
}

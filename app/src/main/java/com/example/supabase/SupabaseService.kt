package com.example.supabase

import com.example.player.LyricLine
import com.example.player.Track
import kotlinx.coroutines.delay

class SupabaseService {

    // Simulated Supabase Database music catalogue with high-quality streamable URLs & Synced Lyrics!
    private val musicCatalogue = listOf(
        Track(
            id = "track_1",
            title = "Neon Horizon",
            artist = "VONIK Cyber",
            album = "Hyperdrive LP",
            durationMs = 164000L, // 2m 44s
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
            coverUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=500&auto=format&fit=crop&q=80",
            lyrics = listOf(
                LyricLine(0L, "[Instrumental Cyber Intro]"),
                LyricLine(8000L, "Estrelas caem sobre a néon city"),
                LyricLine(16000L, "VONIK lidera o nosso som, tão chic"),
                LyricLine(24000L, "Siga o pulso elétrico no seu peito"),
                LyricLine(32000L, "Esse universo brilha do nosso jeito"),
                LyricLine(40000L, "No espelho do futuro azul e prata"),
                LyricLine(48000L, "A batida acelera e nos resgata"),
                LyricLine(56000L, "[Instrumental Chorus Drop]"),
                LyricLine(72000L, "Sua música, sua vibe, seu universo"),
                LyricLine(80000L, "Nessa noite premium, nós somos o verso"),
                LyricLine(88000L, "Sem limites, sem freios, ao vivo"),
                LyricLine(96000L, "VONIK | GANNY, o som exclusivo"),
                LyricLine(104000L, "[Synthesizer Solo]"),
                LyricLine(128000L, "Siga o pulso elétrico no seu peito"),
                LyricLine(136000L, "Esse universo brilha do nosso jeito!"),
                LyricLine(144000L, "[Outro - Fade Out]")
            )
        ),
        Track(
            id = "track_2",
            title = "Midnight Coffee",
            artist = "GANNY Beats",
            album = "Lo-Fi Cafe Vol. 1",
            durationMs = 214000L, // 3m 34s
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
            coverUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=500&auto=format&fit=crop&q=80",
            lyrics = listOf(
                LyricLine(0L, "[Cafeteria Ambience & Rain SFX]"),
                LyricLine(10000L, "Café com chuva nas janelas de vidro"),
                LyricLine(20000L, "O som do piano me deixa aquecido"),
                LyricLine(30000L, "VONIK no fone, isolando o barulho"),
                LyricLine(40000L, "E o tempo para em cada rascunho"),
                LyricLine(50000L, "Nada importa lá fora agora"),
                LyricLine(60000L, "Conversas em tons baixos sem hora"),
                LyricLine(70000L, "Seu universo se expande devagar"),
                LyricLine(80000L, "Basta fechar os olhos e escutar..."),
                LyricLine(90000L, "[Soft Piano Solo]"),
                LyricLine(120000L, "O tempo para em cada rascunho"),
                LyricLine(130000L, "Com GANNY Beats no comando"),
                LyricLine(140000L, "Essa vibe suave vai nos levando"),
                LyricLine(150000L, "[Cozy Rain Fade Out]")
            )
        ),
        Track(
            id = "track_3",
            title = "Digital Afterlife",
            artist = "Lumiere Vonik",
            album = "Retro Futuristic",
            durationMs = 302000L, // 5m 02s
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
            coverUrl = "https://images.unsplash.com/photo-1508700115892-45ecd05ae2ad?w=500&auto=format&fit=crop&q=80",
            lyrics = listOf(
                LyricLine(0L, "[Ambient Pads Opening]"),
                LyricLine(120000L, "Recompondo memórias em pixels de luz"),
                LyricLine(135000L, "Você sente a energia que me conduz"),
                LyricLine(150000L, "Cruzar barreiras virtuais sem fim..."),
                LyricLine(165000L, "A inteligência diz sim"),
                LyricLine(180000L, "Digital, imortal, intocável, real"),
                LyricLine(195000L, "VONIK | GANNY no plano orbital")
            )
        ),
        Track(
            id = "track_4",
            title = "Velvet Waves",
            artist = "Ganny & The Oceans",
            album = "Deep Sea Chillout",
            durationMs = 502000L, // 8m 22s (Long Track)
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
            coverUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=500&auto=format&fit=crop&q=80",
            lyrics = listOf(
                LyricLine(0L, "[Deep Underwater Bass & Wave sound]"),
                LyricLine(15000L, "Ondas de veludo lavam a areia escura"),
                LyricLine(30000L, "Sinto a brisa leve, paz e doçura"),
                LyricLine(45000L, "Som sutil flutuando como sonar"),
                LyricLine(60000L, "Deixe as preocupações afundar"),
                LyricLine(75000L, "VONIK | GANNY te leva ao fundo"),
                LyricLine(90000L, "Desconectados do resto do mundo...")
            )
        ),
        Track(
            id = "track_5",
            title = "Cosmic Slate",
            artist = "VONIK Ambient",
            album = "Silence in Motion",
            durationMs = 354000L, // 5m 54s
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3",
            coverUrl = "https://images.unsplash.com/photo-1446776811953-b23d57bd21aa?w=500&auto=format&fit=crop&q=80",
            lyrics = listOf(
                LyricLine(0L, "[Deep Celestial Space Drone]"),
                LyricLine(30000L, "Flutuando no vazio estelar..."),
                LyricLine(60000L, "Avistando a Terra brilhar de longe..."),
                LyricLine(90000L, "O silêncio do cosmos nos une..."),
                LyricLine(120000L, "VONIK | GANNY: Sua Vibe, Seu Universo.")
            )
        )
    )

    suspend fun fetchCatalogue(): List<Track> {
        delay(1000) // Simulated Supabase fetch latency
        return musicCatalogue
    }

    suspend fun getTrackDetail(id: String): Track? {
        delay(300)
        return musicCatalogue.find { it.id == id }
    }
}

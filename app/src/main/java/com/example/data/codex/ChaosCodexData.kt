package com.example.data.codex

import androidx.annotation.DrawableRes
import com.example.R

enum class CodexCategory(val label: String) {
  ALL("All"),
  CHAOS_MAGICK("Chaos Magick"),
  CHAOS_WITCHCRAFT("Chaos Witchcraft"),
  SERVITORS("Servitors"),
  THREEFOLD_LAW("Law of Threefold"),
}

data class CodexArticle(
  val id: String,
  val title: String,
  val subtitle: String,
  val category: CodexCategory,
  @DrawableRes val imageRes: Int,
  val imageCaption: String,
  val readTimeMinutes: Int,
  val keyTakeaways: List<String>,
  val sections: List<CodexSection>,
)

data class CodexSection(
  val heading: String,
  val body: String,
)

data class PhotoPlate(
  val id: String,
  val title: String,
  val tradition: String,
  @DrawableRes val imageRes: Int,
  val description: String,
)

data class ServitorGuideSection(
  val id: String,
  val title: String,
  val badge: String,
  val isWarning: Boolean,
  val summary: String,
  val points: List<String>,
)

object ChaosCodexData {

  val photoPlates: List<PhotoPlate> = listOf(
    PhotoPlate(
      id = "plate_altar",
      title = "Plate I — The Chaosphere Ritual Desk",
      tradition = "Chaos Magick",
      imageRes = R.drawable.img_chaos_magick_altar,
      description =
        "An oiled slate working surface anchored by a cast-brass eight-pointed Chaosphere, twin beeswax tapers for binary polarity, smoky quartz for grounding excess gnosis, and parchment sigil drafts awaiting activation.",
    ),
    PhotoPlate(
      id = "plate_witchcraft",
      title = "Plate II — Twilight Hedge & Lunar Altar",
      tradition = "Chaos Witchcraft",
      imageRes = R.drawable.img_chaos_witchcraft_nature,
      description =
        "Outdoor Chaos Witchcraft shrine combining wildcrafted mugwort and rosemary, an obsidian scrying mirror set in gnarled oak, and a lunar phase dial—merging animistic folk craft with non-dogmatic experimentation.",
    ),
    PhotoPlate(
      id = "plate_sigils",
      title = "Plate III — Gold & Crimson Sigil Atelier",
      tradition = "Spare Sigil Method",
      imageRes = R.drawable.img_sigil_atelier,
      description =
        "Overhead study of geometric talismans and reduced-letter sigils rendered in metallic gold and crimson ink on indigo rag paper, flanked by a brass drafting compass and raw amethyst.",
    ),
    PhotoPlate(
      id = "plate_servitor",
      title = "Plate IV — The Astral Servitor Vessel",
      tradition = "Construct Magick & Threefold Ethics",
      imageRes = R.drawable.img_servitor_vessel,
      description =
        "An amethyst-crowned brass containment vessel resting inside a chalked geometric boundary. Physical housings anchor an autonomous servitor's scope and provide a clear focus for eventual dissolution.",
    ),
  )

  val articles: List<CodexArticle> = listOf(
    CodexArticle(
      id = "chaos_magick_foundations",
      title = "Chaos Magick: Belief as a Technology",
      subtitle = "Paradigm shifting, Kia, gnosis states, and results-first postmodern occultism",
      category = CodexCategory.CHAOS_MAGICK,
      imageRes = R.drawable.img_chaos_magick_altar,
      imageCaption = "Plate I — Brass Chaosphere and parchment sigil drafts on oiled slate.",
      readTimeMinutes = 7,
      keyTakeaways = listOf(
        "Nothing is true, everything is permitted — belief is treated as an intentional lens rather than dogma.",
        "Gnosis (single-pointed trance) bypasses the psychic censor so intent reaches the subconscious.",
        "Measure practices by verifiable results, synchronicity, and personal transformation.",
      ),
      sections = listOf(
        CodexSection(
          heading = "1. Origins & The Postmodern Break",
          body =
            "Emerging in late-1970s Britain through the pioneering writings of Peter J. Carroll (Liber Null & Psychonaut) and Ray Sherwin (The Book of Results), Chaos Magick stripped ceremonial occultism of rigid hierarchy and Victorian dogma. Drawing from Austin Osman Spare's Zos Kia Cultus, Taoist paradox, and quantum indeterminacy, Chaotes proposed a radical thesis: ritual systems work not because one pantheon is literally supreme, but because intense, focused belief alters perception, probability, and subconscious action.",
        ),
        CodexSection(
          heading = "2. Paradigm Shifting & Meta-Belief",
          body =
            "To a Chaos magician, a worldview—whether Hermetic Qabalah, Norse runes, cybernetic archetypes, or animist spirits—is a temporary operating system. Paradigm shifting means inhabiting a belief system wholeheartedly during a working, then stepping back afterward with detached humor. By refusing to ossify into one fixed truth, the practitioner prevents spiritual stagnation and discovers which symbolic vocabularies produce the sharpest resonance.",
        ),
        CodexSection(
          heading = "3. Kia, Ether & The Eight-Pointed Chaosphere",
          body =
            "Borrowed from Austin Osman Spare, 'Kia' denotes the elusive, non-dual spark of awareness behind individual identity. The eight arrows of the Chaosphere radiate outward in every direction from a central void—signifying infinite possibility, the collapse of absolutes, and the dynamic tension between order and entropy. Unlike static pentagrams, the Chaosphere reminds practitioners that magick flows along paths of least resistance.",
        ),
        CodexSection(
          heading = "4. Gnosis: Inhibitory & Excitatory Gateways",
          body =
            "Everyday analytical thought—the 'psychic censor'—rejects bold declarations of will because it judges them implausible. Gnosis is the altered state of hyper-focused stillness where internal chatter drops to zero. Practitioners reach it via two opposite routes: Inhibitory Gnosis (breath retention, sensory deprivation, fixed-point gazing, meditation) or Excitatory Gnosis (rhythmic drumming, ecstatic dance, intense physical exertion, or overwhelming sensory focus). At the peak of gnosis, a sigil or command is launched cleanly.",
        ),
      ),
    ),
    CodexArticle(
      id = "chaos_witchcraft_craft",
      title = "Chaos Witchcraft: Folk Craft Unbound",
      subtitle = "Animism, kitchen & hedge craft, lunar cycles, and eclectic altar architecture",
      category = CodexCategory.CHAOS_WITCHCRAFT,
      imageRes = R.drawable.img_chaos_witchcraft_nature,
      imageCaption = "Plate II — Mugwort, obsidian scrying mirror, and lunar dial at twilight.",
      readTimeMinutes = 8,
      keyTakeaways = listOf(
        "Chaos Witchcraft marries the visceral, tactile intimacy of folk witchcraft with Chaos Magick's freedom.",
        "Everyday objects—coffee, rosemary, storm water, urban stones—carry potent symbolic weight.",
        "Animistic dialogue treats herbs, tools, and spaces as active collaborators rather than inert props.",
      ),
      sections = listOf(
        CodexSection(
          heading = "1. Where Chaos Magick Meets the Hedge",
          body =
            "While classical Chaos Magick can sometimes feel austere or hyper-intellectual, Chaos Witchcraft roots paradigm fluidity in earth, hearth, and body. Chaos witches work with herbs, candles, knots, poppets, rainwater, and lunar phases—not because an ancient grimoire commands exact measurements, but because sensory textures speak directly to the nervous system. If burning bay leaves inscribed with a sigil feels more electric than chanting in Enochian, the Chaos Witch follows the living current.",
        ),
        CodexSection(
          heading = "2. Intuitive Animism & Local Spirits",
          body =
            "Chaos Witchcraft often adopts a pragmatic animism: treating plants, crossroads, weather fronts, and even household spaces as possessing localized agency. Mugwort opens liminal dreaming and scrying; rosemary clears stagnant emotional static; obsidian absorbs stray psychic chatter. Rather than forcing correspondences from rigid tables, practitioners build personal herbal and mineral dictionaries grounded in direct sensory observation.",
        ),
        CodexSection(
          heading = "3. Lunar Timing & Kitchen Witchery",
          body =
            "Lunar phases offer an intuitive biological metronome. New Moons support planting fresh sigils and quiet introspection; Waxing Moons favor attraction, skill-building, and energizing benevolent servitors; Full Moons amplify clarity, divination, and illumination; Waning Moons excel at banishing, cord-cutting, and dissolving spent constructs. In kitchen and urban craft, stirring intentions into morning tea or sweeping thresholds physically reenacts energetic clearing.",
        ),
        CodexSection(
          heading = "4. Scrying, Divination & Sympathetic Anchors",
          body =
            "Obsidian mirrors, tarot, bone casting, and pendulum work serve as conversational interfaces with the subconscious and liminal environment. Chaos Witches regularly combine sigils with sympathetic craft—tucking a paper glyph beneath a potted plant to let the living roots slowly nourish a long-term goal, or freezing a disruptive habit's sigil in ice to cool impulsive reactivity.",
        ),
      ),
    ),
    CodexArticle(
      id = "sigil_magick_guide",
      title = "Sigil Magick & The Spare Cipher",
      subtitle = "Crafting statements of intent, reducing letters, charging, and letting go",
      category = CodexCategory.CHAOS_MAGICK,
      imageRes = R.drawable.img_sigil_atelier,
      imageCaption = "Plate III — Geometric sigils inked in gold and crimson with brass compass.",
      readTimeMinutes = 6,
      keyTakeaways = listOf(
        "Phrase intents in present-tense, affirmative language—avoid negatives like 'not' or 'never'.",
        "Strip vowels and duplicate letters so the conscious mind forgets the literal sentence.",
        "Release 'lust of result' after charging; obsessive checking chokes synchronicity.",
      ),
      sections = listOf(
        CodexSection(
          heading = "1. Writing the Statement of Intent",
          body =
            "Every effective sigil begins with crystal-clear wording. Write your goal in present tense and positive terms: instead of 'I will not be anxious', write 'I WALK WITH CALM CLARITY'. Avoid vague wishes or contradictory conditions. Precision ensures that your subconscious acts on an unambiguous blueprint.",
        ),
        CodexSection(
          heading = "2. Reduction & Visual Abstraction",
          body =
            "Under Austin Osman Spare's classic method, remove spaces, vowels (optional in modern variants), and duplicate letters until only a compact cluster of unique consonants remains. Those letters are then rotated, overlapped, and fused into a single unrecognizable emblem—or plotted across a Chaosphere wheel or Planetary Kamea grid—so the rational ego can no longer read the sentence literally.",
        ),
        CodexSection(
          heading = "3. Charging & Banishing Lust of Result",
          body =
            "Once drawn, enter brief gnosis—focus exclusively on the geometric form while breathing steadily until the image seems to shimmer or pulse. At the peak of intensity, release it (via visualization, burning parchment, or closing the ritual with laughter) and deliberately pivot to mundane activity. Forgetting the sigil prevents anxious second-guessing from uprooting the seed.",
        ),
      ),
    ),
    CodexArticle(
      id = "servitor_anatomy_guide",
      title = "Servitors: Architecture of Thoughtforms",
      subtitle = "Programming benevolent helpers, avoiding malevolent traps, and clean dissolution",
      category = CodexCategory.SERVITORS,
      imageRes = R.drawable.img_servitor_vessel,
      imageCaption = "Plate IV — Amethyst-crowned brass vessel inside a chalk containment circle.",
      readTimeMinutes = 9,
      keyTakeaways = listOf(
        "A servitor is a deliberately programmed subconscious/astral subroutine anchored to a sigil and vessel.",
        "Benevolent servitors operate with clear ethical boundaries, renewable fuel, and strict kill-switches.",
        "Malevolent servitors invite psychological fragmentation, obsession, and Threefold backlash.",
      ),
      sections = listOf(
        CodexSection(
          heading = "1. What Is a Servitor?",
          body =
            "Whereas a single-shot sigil acts like a flare fired once, a servitor is an ongoing, semi-autonomous thoughtform engineered to perform recurring tasks—guarding focus during deep study, filtering creative blocks, reminding you of healthy boundaries, or harmonizing a home altar. Think of it as an archetypal software agent running inside the interface between your psyche and symbolic reality.",
        ),
        CodexSection(
          heading = "2. Benevolent Servitor Programming",
          body =
            "A well-crafted benevolent servitor specifies: (a) a distinct name and sigil, (b) a narrow, constructive directive ('Alert me to inspiring connections and shield my studio focus'), (c) sustainable, harmless sustenance such as candlelight, gratitude, music, or morning breathwork, (d) a physical anchor like a stone, talisman, or journal page, and (e) an explicit expiration date or dissolution phrase.",
        ),
        CodexSection(
          heading = "3. Malevolent Servitors: Why Practitioners Warn Against Them",
          body =
            "Historically, occult literature also documents malefic or coercive constructs—hexing servitors, fear-feeders, or intrusive watchers. Chaos theorists warn sternly against programming malevolent servitors for two reasons: psychologically, feeding anger, paranoia, or malice into an autonomous subroutine forces your own nervous system to rehearse hostility around the clock; energetically, constructs designed to harm or dominate tend to become parasitic, draining their creator when external targets resist.",
        ),
        CodexSection(
          heading = "4. Dissolution & Reabsorption",
          body =
            "No servitor should run indefinitely without oversight. Always define a non-negotiable kill-switch—such as breaking its vessel, burning its sigil, or speaking a closing command—to thank the construct, dissolve its autonomy, and peacefully reabsorb its momentum back into yourself.",
        ),
      ),
    ),
    CodexArticle(
      id = "law_of_threefold_deep_dive",
      title = "The Law of Threefold Return & Ethics",
      subtitle = "Why projected intent—constructive or destructive—echoes back magnified",
      category = CodexCategory.THREEFOLD_LAW,
      imageRes = R.drawable.img_servitor_vessel,
      imageCaption = "Containment geometry symbolizes balance, accountability, and return.",
      readTimeMinutes = 6,
      keyTakeaways = listOf(
        "Whether understood as Wiccan metaphysics or psychological cybernetics, projected intent shapes the sender.",
        "Malevolent workings fracture inner peace, distort perception, and amplify hostile synchronicities.",
        "Regular auditing and timely dissolution keep your practice grounded, ethical, and sovereign.",
      ),
      sections = listOf(
        CodexSection(
          heading = "1. The Principle of Threefold Resonance",
          body =
            "Associated prominently with modern Witchcraft and respected across many Chaos Witchcraft lineages, the Law of Threefold Return states that whatever force you intentionally release into the world returns to you multiplied threefold—on the mental, emotional, and material planes. Even purely secular Chaos practitioners recognize this as cybernetic feedback: every ritual pattern you reinforce becomes a habit loop inside your own mind.",
        ),
        CodexSection(
          heading = "2. How Threefold Backlash Manifests with Servitors",
          body =
            "Because a servitor operates continuously outside moment-to-moment conscious supervision, an ill-defined or malevolent directive compounds rapidly. A construct programmed to 'punish rivals' cannot distinguish between genuine threats and normal social friction; it trains the creator's subconscious toward hyper-vigilance, bitterness, and self-sabotage. What starts as externalized malice rebounds into sleeplessness, strained relationships, and spiritual exhaustion.",
        ),
        CodexSection(
          heading = "3. Ethical Guardrails in Practice",
          body =
            "Before activating any sigil or servitor, apply the Threefold Audit: (1) Would I welcome the emotional flavor of this working returning to my own doorstep threefold? (2) Does my directive respect the consent and dignity of others? (3) Have I built a clean dissolution trigger so nothing lingers unchecked? Responsible Chaos Magick is not about abandoning ethics—it is about owning absolute responsibility for what you conjure.",
        ),
      ),
    ),
  )

  val servitorGuides: List<ServitorGuideSection> = listOf(
    ServitorGuideSection(
      id = "guide_benevolent",
      title = "Programming Benevolent (Good) Servitors",
      badge = "RECOMMENDED",
      isWarning = false,
      summary =
        "Constructs designed for protection, creative inspiration, focus, emotional grounding, and harmonious support.",
      points = listOf(
        "Single Clear Directive: Give one cohesive job (e.g., 'Anchor calm focus during study and filter distractions').",
        "Clean Sustenance: Fuel with renewable, uplifting offerings—candle flame, incense smoke, solar/lunar light, or conscious gratitude.",
        "Strict Non-Harm Clause: Explicitly embed 'Act only in harmony with my highest wellbeing and without harm to any being.'",
        "Physical Housing: Anchor to a dedicated crystal, brass charm, or drawn sigil card kept on your desk or altar.",
        "Scheduled Review & Kill-Switch: Check energy on the dashboard weekly and dissolve cleanly once the goal is fulfilled.",
      ),
    ),
    ServitorGuideSection(
      id = "guide_malevolent",
      title = "Malevolent (Dark) Servitors — Cautionary Analysis",
      badge = "HIGH RISK",
      isWarning = true,
      summary =
        "Why coercive, vengeful, or parasitic constructs are documented solely as warnings—and how they destabilize the practitioner.",
      points = listOf(
        "Parasitic Backlash: Constructs fed by anger, fear, or resentment cannot generate energy sustainably; once their target is out of reach, they siphon focus and mood from their creator.",
        "Runaway Obsession: Malefic servitors reinforce hostile neural pathways, trapping the practitioner in paranoia, confirmation bias, and emotional reactivity.",
        "Unintended Collateral Harm: Vague aggressive commands ('make them suffer') spill unpredictably onto bystanders, work, and personal peace.",
        "Loss of Sovereignty: If a dark construct lacks an airtight kill-switch, dismantling the psychological habit pattern takes sustained banishing and shadow integration.",
      ),
    ),
    ServitorGuideSection(
      id = "guide_threefold",
      title = "The Law of Threefold Return — Mandatory Warning",
      badge = "THREEFOLD LAW",
      isWarning = true,
      summary =
        "Every servitor acts as an amplifier of its creator's intent. Harm sent outward rebounds across mind, body, and circumstance.",
      points = listOf(
        "1x Mental Plane: What you program into a servitor programs your own subconscious attention and dreamscape.",
        "2x Emotional Plane: Benevolent constructs cultivate serenity and resilience; malevolent constructs breed anxiety and bitterness.",
        "3x Circumstantial Plane: Actions ripple outward through synchronicity and social reality—returning their exact moral signature multiplied.",
        "Remedy for Rogue Constructs: Immediately mark the servitor Dissolving/Dissolved on your dashboard, physically clear its vessel with salt/smoke, and declare its purpose complete.",
      ),
    ),
  )
}

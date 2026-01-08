package com.askitloud.hard75challengetracker.domain.model

/**
 * Motivational quotes for the challenge.
 * Strict and discipline-focused tone.
 */
object MotivationalQuotes {
    
    val quotes = listOf(
        Quote(
            text = "Discipline is choosing between what you want now and what you want most.",
            author = "Abraham Lincoln"
        ),
        Quote(
            text = "The pain of discipline is nothing like the pain of disappointment.",
            author = "Justin Langer"
        ),
        Quote(
            text = "We don't rise to the level of our expectations, we fall to the level of our training.",
            author = "Archilochus"
        ),
        Quote(
            text = "Motivation gets you started. Discipline keeps you going.",
            author = "Jim Rohn"
        ),
        Quote(
            text = "You will never always be motivated. You have to learn to be disciplined.",
            author = "Unknown"
        ),
        Quote(
            text = "The only person you are destined to become is the person you decide to be.",
            author = "Ralph Waldo Emerson"
        ),
        Quote(
            text = "Hard choices, easy life. Easy choices, hard life.",
            author = "Jerzy Gregorek"
        ),
        Quote(
            text = "Success isn't owned. It's leased. And rent is due every day.",
            author = "J.J. Watt"
        ),
        Quote(
            text = "The resistance that you fight physically in the gym and the resistance that you fight in life can only build a strong character.",
            author = "Arnold Schwarzenegger"
        ),
        Quote(
            text = "Don't count the days, make the days count.",
            author = "Muhammad Ali"
        ),
        Quote(
            text = "The body achieves what the mind believes.",
            author = "Napoleon Hill"
        ),
        Quote(
            text = "What you do every day matters more than what you do once in a while.",
            author = "Gretchen Rubin"
        ),
        Quote(
            text = "Champions don't do extraordinary things. They do ordinary things, but they do them without thinking.",
            author = "Charles Duhigg"
        ),
        Quote(
            text = "The only way to prove that you're a good sport is to lose.",
            author = "Ernie Banks"
        ),
        Quote(
            text = "Your body can stand almost anything. It's your mind you have to convince.",
            author = "Unknown"
        ),
        Quote(
            text = "Mental toughness is spartanism with qualities of sacrifice, self-denial, dedication.",
            author = "Vince Lombardi"
        ),
        Quote(
            text = "Suffer the pain of discipline or suffer the pain of regret.",
            author = "Jim Rohn"
        ),
        Quote(
            text = "The difference between a successful person and others is not lack of strength, not lack of knowledge, but rather lack of will.",
            author = "Vince Lombardi"
        ),
        Quote(
            text = "It's not about being the best. It's about being better than you were yesterday.",
            author = "Unknown"
        ),
        Quote(
            text = "If you're going through hell, keep going.",
            author = "Winston Churchill"
        ),
        Quote(
            text = "The pain you feel today will be the strength you feel tomorrow.",
            author = "Unknown"
        ),
        Quote(
            text = "You don't have to be extreme, just consistent.",
            author = "Unknown"
        ),
        Quote(
            text = "Every champion was once a contender who refused to give up.",
            author = "Rocky Balboa"
        ),
        Quote(
            text = "Obsessed is a word the lazy use to describe the dedicated.",
            author = "Unknown"
        ),
        Quote(
            text = "The only bad workout is the one that didn't happen.",
            author = "Unknown"
        )
    )
    
    fun getRandomQuote(): Quote = quotes.random()
    
    fun getQuoteForDay(dayNumber: Int): Quote {
        return quotes[dayNumber % quotes.size]
    }
}

data class Quote(
    val text: String,
    val author: String
)


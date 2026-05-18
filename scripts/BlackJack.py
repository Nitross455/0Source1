import random
import math
import sys
import json
import uuid
import os
import tempfile
import io

# El más complicado BLACKJACK
# Configurar stdout para UTF-8 en Windows
if sys.platform == "win32":
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
    sys.stderr = io.TextIOWrapper(sys.stderr.buffer, encoding='utf-8')

# Usar tempfile para guardar estados persistentes
SESSIONS_DIR = os.path.join(tempfile.gettempdir(), "blackjack_sessions")
if not os.path.exists(SESSIONS_DIR):
    os.makedirs(SESSIONS_DIR)

dict_values = {"A": 11, "J": 10, "Q": 10, "K": 10}

# Function to compute values
def func_values(array):
    aces = 0
    value = 0
    for char in array:
        charN = char[:-1]
        if charN in dict_values:
            value += dict_values[charN]
            if charN == "A":
                aces += 1
        elif charN in {"2", "3", "4", "5", "6", "7", "8", "9", "10"}:
            value += int(charN)
    while value > 21 and aces > 0:
        value -= 10
        aces -= 1
    return value

# Deck Builder
def build_deck(n_decks):
    suits = ["♠", "♥", "♦", "♣"]
    values = ["A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"]
    deck = [f"{v}{suit}" for suit in suits for v in values]
    total_deck = deck * n_decks
    random.shuffle(total_deck)
    return total_deck


def draw_card(deck):
    return deck.pop()


def dealer_play(dealer_cards, deck):
    if len(dealer_cards) == 1:
        dealer_cards.append(draw_card(deck))
    while func_values(dealer_cards) < 17:
        dealer_cards.append(draw_card(deck))
    return dealer_cards, deck

# Main to Blackjack
def blackjack_start(money, bet, n_decks=1):
    deck = build_deck(n_decks)
    reshuffle = False
    if len(deck) < (52 * n_decks) // 4:
        deck = build_deck(n_decks)
        reshuffle = True
    player_cards = [draw_card(deck), draw_card(deck)]
    dealer_cards = [draw_card(deck)]
    player_total = func_values(player_cards)
    dealer_total = func_values(dealer_cards)
    natural = False
    phase = "PLAYER_TURN"
    message = ""
    if player_total == 21:
        natural = True
        phase = "DEALER_TURN"
    return {
        "money": money,
        "bet": bet,
        "deck": deck,
        "deck_size": len(deck),
        "player_cards": player_cards,
        "dealer_cards": dealer_cards,
        "player_total": player_total,
        "dealer_total": dealer_total,
        "phase": phase,
        "can_double": True,
        "reshuffle": reshuffle,
        "natural": natural,
        "result": "NONE",
        "message": message
    }


def blackjack_step(state, action):
    money = state["money"]
    bet = state["bet"]
    deck = state["deck"]
    player_cards = state["player_cards"]
    dealer_cards = state["dealer_cards"]
    phase = state["phase"]
    can_double = state["can_double"]
    natural = state["natural"]
    result = "NONE"
    message = ""

    if phase == "PLAYER_TURN":
        if action == "hit":
            player_cards.append(draw_card(deck))
            can_double = False
            player_total = func_values(player_cards)
            if player_total > 21:
                money -= bet
                phase = "ROUND_END"
                result = "LOSE"
                message = "Player busts"
            else:
                message = "Player hits"
        elif action == "double":
            if can_double and money >= bet:
                bet *= 2
                player_cards.append(draw_card(deck))
                can_double = False
                player_total = func_values(player_cards)
                if player_total > 21:
                    money -= bet
                    phase = "ROUND_END"
                    result = "LOSE"
                    message = "Player busts after double"
                else:
                    phase = "DEALER_TURN"
                    message = "Player doubles"
            else:
                message = "Invalid double"
        elif action == "stay":
            can_double = False
            phase = "DEALER_TURN"
            message = "Player stays"
        else:
            message = "Invalid action"

    if phase == "DEALER_TURN":
        dealer_cards, deck = dealer_play(dealer_cards, deck)
        player_total = func_values(player_cards)
        dealer_total = func_values(dealer_cards)
        if natural:
            if dealer_total == 21 and len(dealer_cards) == 2:
                result = "PUSH"
                message = "Dealer matches blackjack"
            else:
                money += math.floor(bet * 1.5)
                result = "WIN"
                message = "Blackjack!"
        else:
            if dealer_total > 21:
                money += bet
                result = "WIN"
                message = "Dealer busts"
            elif dealer_total > player_total:
                money -= bet
                result = "LOSE"
                message = "Dealer wins"
            elif dealer_total < player_total:
                money += bet
                result = "WIN"
                message = "Player wins"
            else:
                result = "PUSH"
                message = "Tie"
        phase = "ROUND_END"

    return {
        "money": money,
        "bet": bet,
        "deck": deck,
        "deck_size": len(deck),
        "player_cards": player_cards,
        "dealer_cards": dealer_cards,
        "player_total": func_values(player_cards),
        "dealer_total": func_values(dealer_cards),
        "phase": phase,
        "can_double": can_double,
        "natural": natural,
        "result": result,
        "message": message
    }


def encode_state(state):
    session_id = str(uuid.uuid4())
    state_file = os.path.join(SESSIONS_DIR, f"{session_id}.json")
    with open(state_file, "w", encoding="utf-8") as f:
        json.dump(state, f, separators=(",", ":"), ensure_ascii=False)
    state_copy = dict(state)
    state_copy.pop("deck", None)
    state_copy["session_id"] = session_id
    return state_copy


def load_state(session_id):
    state_file = os.path.join(SESSIONS_DIR, f"{session_id}.json")
    if not os.path.exists(state_file):
        return None
    with open(state_file, "r", encoding="utf-8") as f:
        return json.load(f)


def save_state(session_id, state):
    state_file = os.path.join(SESSIONS_DIR, f"{session_id}.json")
    with open(state_file, "w", encoding="utf-8") as f:
        json.dump(state, f, separators=(",", ":"), ensure_ascii=False)


def print_json(data):
    print(json.dumps(data, separators=(",", ":"), ensure_ascii=False))


def main():
    if len(sys.argv) < 2:
        print_json({"error": "Expected mode: start or step"})
        sys.exit(2)

    mode = sys.argv[1]
    if mode == "start":
        if len(sys.argv) != 4:
            print_json({"error": "Expected args: start money bet"})
            sys.exit(2)
        try:
            money = int(sys.argv[2])
            bet = int(sys.argv[3])
        except ValueError:
            print_json({"error": "Money and bet must be integers"})
            sys.exit(3)
        state = blackjack_start(money, bet)
        output = encode_state(state)
        print_json(output)
    elif mode == "step":
        if len(sys.argv) != 4:
            print_json({"error": "Expected args: step session_id action"})
            sys.exit(2)
        session_id = sys.argv[2]
        action = sys.argv[3]
        state = load_state(session_id)
        if state is None:
            print_json({"error": "Invalid session ID"})
            sys.exit(4)
        state = blackjack_step(state, action)
        save_state(session_id, state)
        output = encode_state(state)
        print_json(output)
    else:
        print_json({"error": "Unknown mode: " + mode})
        sys.exit(2)


if __name__ == "__main__":
    main()

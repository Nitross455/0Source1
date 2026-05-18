import random
import math

# El más complicado BLACKJACK

# Dictionary
dict_values = {"A": 11, "J": 10, "Q": 10, "K": 10}

# Function to values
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
    value = ["A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"]
    baraja = [f"{v}{p}" for p in suits for v in value]
    total_deck = baraja * n_decks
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
def blackjack_start(money, bet, deck, n_decks):
    reshuffle = False
    if len(deck) < (52 * n_decks) // 4:
        deck = build_deck(n_decks)
        reshuffle = True
    player_cards = []
    dealer_cards = []
    player_cards.append(draw_card(deck))
    dealer_cards.append(draw_card(deck))
    player_cards.append(draw_card(deck))
    player_total = func_values(player_cards)
    dealer_total = func_values(dealer_cards)
    natural = False
    phase = "PLAYER_TURN"
    message = ""
    # Blackjack natural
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
    # ---------- PLAYER TURN ----------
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
    # ---------- DEALER TURN ----------
    if phase == "DEALER_TURN":
        dealer_cards, deck = dealer_play(dealer_cards, deck)
        player_total = func_values(player_cards)
        dealer_total = func_values(dealer_cards)
        # Natural blackjack payout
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
    
# Second and last to design ROULETTE!!
roulette_dict = { 0: "0",
    1: "■",  2: "▢",  3: "■",  4: "▢",  5: "■",  6: "▢", 7: "■",  8: "▢",  9: "■", 10: "▢", 11: "▢", 12: "■", 13: "▢", 14: "■", 15: "▢", 16: "■", 17: "▢", 18: "■",
    19: "■", 20: "▢", 21: "■", 22: "▢", 23: "■", 24: "▢", 25: "■", 26: "▢", 27: "■", 28: "▢", 29: "▢", 30: "■", 31: "▢", 32: "■", 33: "▢", 34: "■", 35: "▢", 36: "■" }

def roulette(Money, type_bet, action_bet,bet_val):
    roulette_slot = random.randint(0,36)
    char = roulette_dict[roulette_slot]
    Money-=bet_val
    match type_bet:

        case "number":
            if action_bet == roulette_slot:
                Money+=bet_val*35
                
        case "color":
            if action_bet == 1 and char == "■":
                Money+=bet_val*2
            elif action_bet == 2 and char == "▢":
                Money+=bet_val*2
            
        case "dozen":
            if action_bet == 1 and 0 < roulette_slot < 13:
                Money+=bet_val*3
            elif action_bet == 2 and 12 < roulette_slot < 25:
                Money+=bet_val*3
            elif action_bet == 3 and 24 < roulette_slot < 37:
                Money+=bet_val*3

        case "parity":
            if action_bet == 1 and roulette_slot%2 == 1:
                Money+=bet_val*2
            elif action_bet == 2 and roulette_slot%2 == 0 and roulette_slot != 0:
                Money+=bet_val*2

        case "half":
            if action_bet == 1 and 0 < roulette_slot < 19:
                Money+=bet_val*2
            elif action_bet == 2 and 18 < roulette_slot < 37:
                Money+=bet_val*2
    return {
        "Money": Money,
        "Roulette_Num": roulette_slot,
        "Roulette_Char": char
    }

# Tercero en empezar a programar y el tercer juego ¿Quién lo diría?

#----------------------------------------------------Modificado, casi listo
# MULT FUNC for slots
def multiplier(rowf):
    if rowf == "☹":
        mult = 0
    elif rowf == "+":
        mult = 1
    elif rowf == "*":
        mult = 5
    elif rowf == "^":
        mult = 25
    else:
        mult = 200
    return mult

#Main for slots
def slotspin(Money, bet):
    n = 3
    slots = [[""] * n for _ in range(n)]
    slot = ""
    Money -= bet
    for i in range(n):
        for j in range(n):
            randomizer = random.randint(1, 10000)
            if randomizer < 1801:
                slot = "☹"
            elif randomizer < 6721:
                slot = "+"
            elif randomizer < 8771:
                slot = "*"
            elif randomizer < 9591:
                slot = "^"
            else:
                slot = "$"
            slots[i][j] = slot

    wins = 0
    multi = 0

    # rows
    for row in slots:
        if all(symbol == row[0] for symbol in row) and row[0] != "☹":
            wins += 1
            multi += multiplier(row[0])

    # 1diagonal
    diag1 = [slots[i][i] for i in range(n)]
    if all(symbol == diag1[0] for symbol in diag1) and diag1[0] != "☹":
        wins += 1
        multi += multiplier(diag1[0])

    # 2diagonal
    diag2 = [slots[i][n - 1 - i] for i in range(n)]
    if all(symbol == diag2[0] for symbol in diag2) and diag2[0] != "☹":
        wins += 1
        multi += multiplier(diag2[0])

    if wins >= 1:
        Money += bet*multi
    
    return {
        "Money": Money,
        "Wins": wins,
        "Multiplier": multi,
        "Row_1": slots[0],
        "Row_2": slots[1],
        "Row_3": slots[2],
    }
#----------------------------------------------------Modificado, casi listo



#----------------------------------------------------Modificado, casi listo
# Dados, basado en el juego de feria donde el 7 tenía un diablito
# Dictionary of mult
dic_mult = {2: 35, 12: 35, 3: 17, 11: 17, 4: 11, 10: 11, 5: 8, 9: 8, 6: 6, 8: 6, 7: 5}
# Function to win

def dices(Money, bet_val, user_num):
    Money -= bet_val
    dice1 = random.randint(1, 6)
    dice2 = random.randint(1, 6)
    Result =  dice1+dice2
    if user_num == Result:
        mult = dic_mult[user_num]
        Money = Money + bet_val*mult      
    return{
        "Money": Money,
        "Dice_1": dice1,
        "Dice_2": dice2,
        "Result": Result,
        "Multiplier": dic_mult[user_num] if user_num == Result else 0
    }
#----------------------------------------------------Modificado, casi listo


def coin(Money, election, bet_val):
    house_num = random.randint(1, 2)
    Money -= bet_val
    match election:
        case "heads":
            if house_num == 1:
                Money += 2*bet_val       
        case "tails":
            if house_num == 2:
                Money += 2*bet_val
    return {
        "Money": Money,
        "House_Num": house_num
    }

# -----------------------------------------------------Chicken pollo
def road_selection(Hardness):
    match Hardness:
        case "easy":
            loose_cap = 21
            pass_reward = 1.17
        case "medium":
            loose_cap = 26
            pass_reward = 1.28
        case "hard":
            loose_cap = 34
            pass_reward = 1.49
        case "insane":
            loose_cap = 50
            pass_reward = 1.99
    return {
        "loose_cap": loose_cap,
        "pass_reward": pass_reward,
        "current_mult": 1
    }

def chicken(Money, election, bet_val, loose_cap, pass_reward, current_mult):
    loose = 0
    match election:
        case "cross":
            road = random.randint(1, 100)
            if road > loose_cap:
                current_mult *= pass_reward
            else:
                loose = 1
                Money -= bet_val
                current_mult = 1
        case "chickened_out":
            Money += math.floor(current_mult* bet_val)
            current_mult = 1
    return {
        "Money": Money,
        "Loose": loose,
        "Loose_Cap": loose_cap,
        "Pass_Reward": pass_reward,
        "Current_Mult": current_mult
    }

# -----------------------------------------------------Chicken pollo
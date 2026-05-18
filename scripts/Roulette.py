import random
import sys
import json

roulette_dict = {
    0: "Cero",
    1: "Rojo",  2: "Negro",  3: "Rojo",  4: "Negro",  5: "Rojo",  6: "Negro", 7: "Rojo",  8: "Negro",  9: "Rojo", 10: "Negro", 11: "Negro", 12: "Rojo", 13: "Negro", 14: "Rojo", 15: "Negro", 16: "Rojo", 17: "Negro", 18: "Rojo",
    19: "Rojo", 20: "Negro", 21: "Rojo", 22: "Negro", 23: "Rojo", 24: "Negro", 25: "Rojo", 26: "Negro", 27: "Rojo", 28: "Negro", 29: "Negro", 30: "Rojo", 31: "Negro", 32: "Rojo", 33: "Negro", 34: "Rojo", 35: "Negro", 36: "Rojo"
}

def roulette(Money, bet_val, type_bet, action_bet):
    roulette_slot = random.randint(0, 36)
    char = roulette_dict[roulette_slot]
    Money -= bet_val
    multiplier = 0
    win = False

    match type_bet:
        case "number":
            if action_bet == roulette_slot:
                Money += bet_val * 35
                multiplier = 35
                win = True

        case "color":
            if action_bet == 1 and char == "Rojo":
                Money += bet_val * 2
                multiplier = 2
                win = True
            elif action_bet == 2 and char == "Negro":
                Money += bet_val * 2
                multiplier = 2
                win = True

        case "dozen":
            if action_bet == 1 and 0 < roulette_slot < 13:
                Money += bet_val * 3
                multiplier = 3
                win = True
            elif action_bet == 2 and 12 < roulette_slot < 25:
                Money += bet_val * 3
                multiplier = 3
                win = True
            elif action_bet == 3 and 24 < roulette_slot < 37:
                Money += bet_val * 3
                multiplier = 3
                win = True

        case "parity":
            if action_bet == 1 and roulette_slot % 2 == 1:
                Money += bet_val * 2
                multiplier = 2
                win = True
            elif action_bet == 2 and roulette_slot % 2 == 0 and roulette_slot != 0:
                Money += bet_val * 2
                multiplier = 2
                win = True

        case "half":
            if action_bet == 1 and 0 < roulette_slot < 19:
                Money += bet_val * 2
                multiplier = 2
                win = True
            elif action_bet == 2 and 18 < roulette_slot < 37:
                Money += bet_val * 2
                multiplier = 2
                win = True

    return {
        "Money": Money,
        "Roulette_Num": roulette_slot,
        "Roulette_Char": char,
        "Multiplier": multiplier,
        "Win": win,
        "Bet_Type": type_bet,
        "Action_Bet": action_bet
    }


if __name__ == "__main__":
    if len(sys.argv) != 5:
        print(json.dumps({"error": "Expected 4 args: Money bet_val type_bet action_bet"}))
        sys.exit(2)

    try:
        money = int(sys.argv[1])
        bet_val = int(sys.argv[2])
        type_bet = sys.argv[3]
        action_bet = int(sys.argv[4])
    except ValueError:
        print(json.dumps({"error": "Argumentos inválidos"}))
        sys.exit(3)

    result = roulette(money, bet_val, type_bet, action_bet)
    print(json.dumps(result))

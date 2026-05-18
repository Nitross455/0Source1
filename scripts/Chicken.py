import random
import math
import sys
import json
import io

# Configurar stdout para UTF-8 en Windows
if sys.platform == "win32":
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
    sys.stderr = io.TextIOWrapper(sys.stderr.buffer, encoding='utf-8')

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

def chicken(Money, election, bet_val, loose_cap, pass_reward, current_mult, path):
    loose = 0
    road_roll = None
    if not path:
        path = "🐔"
    match election:
        case "cross":
            road_roll = random.randint(1, 100)
            if road_roll > loose_cap:
                current_mult *= pass_reward
                path += " → ✅"
            else:
                loose = 1
                current_mult = 1
                path += " → 💥"
        case "chickened_out":
            payout = math.floor(current_mult * bet_val)
            Money += payout
            current_mult = 1
            path += " → 🏁"
    result = {
        "Money": Money,
        "Loose": loose,
        "Loose_Cap": loose_cap,
        "Pass_Reward": pass_reward,
        "Current_Mult": current_mult,
        "Chicken": "🐔",
        "Path": path,
        "Road_Roll": road_roll if road_roll is not None else 0
    }
    return result

if __name__ == "__main__":
    # Expect six args: money bet_val hardness election current_mult path
    if len(sys.argv) != 7:
        print(json.dumps({"error": "Expected 6 args: money bet_val hardness election current_mult path"}, ensure_ascii=False))
        sys.exit(2)
    try:
        money = int(sys.argv[1])
        bet_val = int(sys.argv[2])
        hardness = sys.argv[3]
        election = sys.argv[4]
        current_mult = float(sys.argv[5])
        path = sys.argv[6]
    except ValueError:
        print(json.dumps({"error": "Money, bet_val, current_mult must be numbers"}, ensure_ascii=False))
        sys.exit(3)

    road = road_selection(hardness)
    result = chicken(money, election, bet_val, road["loose_cap"], road["pass_reward"], current_mult, path)
    print(json.dumps(result, ensure_ascii=False))

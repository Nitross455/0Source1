import random
import sys
import json

def coin(Money, bet_val, user_num):
    # user_num: 1 = heads, 2 = tails
    house_num = random.randint(1, 2)
    Money -= bet_val
    
    multiplier = 0
    if user_num == house_num:
        multiplier = 1
        Money += 2 * bet_val
    
    return {
        "Money": Money,
        "Dice_1": user_num,
        "Dice_2": house_num,
        "Result": house_num,
        "Multiplier": multiplier
    }

if __name__ == "__main__":
    # Expect three args: Money bet_val user_num
    if len(sys.argv) != 4:
        print(json.dumps({"error": "Expected 3 args: Money bet_val user_num"}))
        sys.exit(2)
    try:
        money = int(sys.argv[1])
        bet_val = int(sys.argv[2])
        user_num = int(sys.argv[3])
    except ValueError:
        print(json.dumps({"error": "Arguments must be integers"}))
        sys.exit(3)

    result = coin(money, bet_val, user_num)
    print(json.dumps(result))
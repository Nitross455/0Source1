import random
import sys
import json

dic_mult = {2: 34, 12: 34, 3: 16, 11: 16, 4: 10, 10: 10, 5: 7, 9: 7, 6: 5, 8: 5, 7: 4}

def dices(Money, bet_val, user_num):
    Money -= bet_val
    dice1 = random.randint(1, 6)
    dice2 = random.randint(1, 6)
    Result =  dice1 + dice2
    if user_num == Result:
        mult = dic_mult[user_num]
        Money = Money + bet_val * mult      
    
    return {
        "Money": Money,
        "Dice_1": dice1,
        "Dice_2": dice2,
        "Result": Result,
        "Multiplier": dic_mult[user_num] if user_num == Result else 0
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

    result = dices(money, bet_val, user_num)
    print(json.dumps(result))
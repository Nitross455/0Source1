import random
import sys
import json

def multiplier(rowf):
    if rowf == "_":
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
                slot = "_"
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

if __name__ == "__main__":
    Money = int(sys.argv[1])
    bet = int(sys.argv[2])
    result = slotspin(Money, bet)
    print(json.dumps(result))
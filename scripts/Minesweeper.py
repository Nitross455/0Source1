import sys
import random
import math

# Variables globales
board_oculto = []
board_visible = []
rows, cols, mines = 0, 0, 0
celdas_seguras_totales = 0
casillas_descubiertas = 0
game_state = "JUGANDO"
apuesta = 0
max_multiplicador = 1.0

def init_game(r, c, m, a):
    global board_oculto, board_visible, rows, cols, mines, celdas_seguras_totales
    global casillas_descubiertas, game_state, apuesta, max_multiplicador
    
    rows, cols, mines, apuesta = r, c, m, a
    game_state = "JUGANDO"
    casillas_descubiertas = 0
    
    celdas_totales = rows * cols
    celdas_seguras_totales = celdas_totales - mines
    
    # Calcular el multiplicador objetivo usando la misma fórmula y el número total de seguras
    if celdas_seguras_totales > 0:
        max_multiplicador = 0.95 * (math.comb(25, celdas_seguras_totales) / math.comb(25 - mines, celdas_seguras_totales))
    else:
        max_multiplicador = 1.0
        
    board_oculto = [['S' for _ in range(cols)] for _ in range(rows)]
    board_visible = [['?' for _ in range(cols)] for _ in range(rows)]
    
    mines_placed = 0
    while mines_placed < mines:
        rr = random.randint(0, rows - 1)
        cc = random.randint(0, cols - 1)
        if board_oculto[rr][cc] != 'M':
            board_oculto[rr][cc] = 'M'
            mines_placed += 1

def get_current_mult_and_prize():
    # Si no has jugado, el multiplicador es 1x (tu apuesta inicial)
    if casillas_descubiertas == 0:
        # Target es el mult para el primer clic
        d_next = 1
        numerator_next = math.comb(25, d_next)
        denominator_next = math.comb(25 - mines, d_next)
        target_mult = 0.95 * (numerator_next / denominator_next)
        return 1.0, round(target_mult, 2), float(apuesta)
    
    # El multiplicador crece gradualmente por cada casilla descubierta
    d = casillas_descubiertas
    numerator = math.comb(25, d)
    denominator = math.comb(25 - mines, d)
    current_mult = 0.95 * (numerator / denominator)
    
    # Target es el mult para el siguiente clic
    d_next = d + 1
    if d_next <= celdas_seguras_totales:
        numerator_next = math.comb(25, d_next)
        denominator_next = math.comb(25 - mines, d_next)
        target_mult = 0.95 * (numerator_next / denominator_next)
    else:
        target_mult = current_mult  # Ya no hay más clics
    
    current_prize = math.floor(apuesta * current_mult)
    return round(current_mult, 2), round(target_mult, 2), round(current_prize, 2)

def reveal(r, c):
    global casillas_descubiertas, game_state
    if game_state != "JUGANDO" or board_visible[r][c] != '?':
        return

    if board_oculto[r][c] == 'M':
        game_state = "DERROTA"
        # Mostrar todas las minas
        for i in range(rows):
            for j in range(cols):
                if board_oculto[i][j] == 'M':
                    board_visible[i][j] = 'M'
    else:
        board_visible[r][c] = 'S'
        casillas_descubiertas += 1
        
        # Comprobar si ganó todo el tablero
        if casillas_descubiertas == celdas_seguras_totales:
            game_state = "VICTORIA"
            # Mostrar dónde estaban las minas restantes
            for i in range(rows):
                for j in range(cols):
                    if board_oculto[i][j] == 'M':
                        board_visible[i][j] = 'M'

def cash_out():
    global game_state
    # Solo puedes retirarte si el juego está activo y has descubierto al menos una casilla
    if game_state == "JUGANDO" and casillas_descubiertas > 0:
        game_state = "RETIRO"
        # Mostrar las minas para comprobar que no estaba arreglado
        for i in range(rows):
            for j in range(cols):
                if board_oculto[i][j] == 'M':
                    board_visible[i][j] = 'M'

def print_state():
    mult, target_mult, prize = get_current_mult_and_prize()
    print(game_state)
    print(f"{mult:.2f}")
    print(f"{target_mult:.2f}")
    print(f"{prize:.2f}")
    for row in board_visible:
        print(' '.join(row))
    print("FIN_TURNO")
    sys.stdout.flush()

if __name__ == "__main__":
    for line in sys.stdin:
        parts = line.strip().split()
        if not parts: continue
            
        cmd = parts[0]
        if cmd == "INIT":
            init_game(int(parts[1]), int(parts[2]), int(parts[3]), int(parts[4]))
            print_state()
        elif cmd == "CLICK":
            reveal(int(parts[1]), int(parts[2]))
            print_state()
        elif cmd == "CASHOUT":
            cash_out()
            print_state()
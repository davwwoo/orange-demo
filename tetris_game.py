import tkinter as tk
import random
import time

# --- Configuration ---
CELL_SIZE = 30  # Size of each cell in pixels
GAME_WIDTH = 10  # Number of cells wide
GAME_HEIGHT = 20  # Number of cells high
BOARD_COLOR = "#000000"  # Black
EMPTY_CELL = None
FALL_SPEED = 500  # milliseconds per step

# --- Tetromino Shapes and Colors ---
SHAPES = {
    'I': [[1, 1, 1, 1]],
    'J': [[1, 0, 0], [1, 1, 1]],
    'L': [[0, 0, 1], [1, 1, 1]],
    'O': [[1, 1], [1, 1]],
    'S': [[0, 1, 1], [1, 1, 0]],
    'T': [[0, 1, 0], [1, 1, 1]],
    'Z': [[1, 1, 0], [0, 1, 1]]
}

COLORS = {
    'I': 'cyan',
    'J': 'blue',
    'L': 'orange',
    'O': 'yellow',
    'S': 'green',
    'T': 'purple',
    'Z': 'red'
}

class TetrisGame:
    def __init__(self, master):
        self.master = master
        master.title("Python Tetris")
        master.geometry(f"{GAME_WIDTH * CELL_SIZE}x{GAME_HEIGHT * CELL_SIZE}")
        master.resizable(False, False)

        self.canvas = tk.Canvas(master, width=GAME_WIDTH * CELL_SIZE, height=GAME_HEIGHT * CELL_SIZE, bg=BOARD_COLOR)
        self.canvas.pack()

        self.board = [[EMPTY_CELL for _ in range(GAME_WIDTH)] for _ in range(GAME_HEIGHT)]
        self.current_piece = None
        self.current_color = None
        self.current_x = 0
        self.current_y = 0
        self.game_over = False
        self.score = 0

        self.master.bind("<Left>", self.move_left)
        self.master.bind("<Right>", self.move_right)
        self.master.bind("<Down>", self.soft_drop)
        self.master.bind("<Up>", self.rotate_piece)
        self.master.bind("<space>", self.hard_drop)

        self.new_piece()
        self.update_game()

    def new_piece(self):
        shape_name = random.choice(list(SHAPES.keys()))
        self.current_piece = SHAPES[shape_name]
        self.current_color = COLORS[shape_name]
        self.current_x = GAME_WIDTH // 2 - len(self.current_piece[0]) // 2
        self.current_y = 0

        if self.check_collision(self.current_piece, self.current_x, self.current_y):
            self.game_over = True
            self.draw_game_over()
        self.draw_board()

    def draw_board(self):
        self.canvas.delete("all")
        for y in range(GAME_HEIGHT):
            for x in range(GAME_WIDTH):
                cell_color = self.board[y][x]
                if cell_color:
                    self.draw_cell(x, y, cell_color)

        if self.current_piece and not self.game_over:
            for y, row in enumerate(self.current_piece):
                for x, cell in enumerate(row):
                    if cell:
                        self.draw_cell(self.current_x + x, self.current_y + y, self.current_color)
    
    def draw_cell(self, x, y, color):
        self.canvas.create_rectangle(
            x * CELL_SIZE, y * CELL_SIZE,
            (x + 1) * CELL_SIZE, (y + 1) * CELL_SIZE,
            fill=color, outline="white"
        )

    def check_collision(self, piece, x_offset, y_offset):
        for y, row in enumerate(piece):
            for x, cell in enumerate(row):
                if cell:
                    board_x = x_offset + x
                    board_y = y_offset + y

                    if not (0 <= board_x < GAME_WIDTH and 0 <= board_y < GAME_HEIGHT):
                        return True  # Out of bounds

                    if self.board[board_y][board_x] is not EMPTY_CELL:
                        return True  # Collision with existing block
        return False

    def merge_piece(self):
        for y, row in enumerate(self.current_piece):
            for x, cell in enumerate(row):
                if cell:
                    self.board[self.current_y + y][self.current_x + x] = self.current_color
        self.current_piece = None
        self.check_lines()

    def check_lines(self):
        lines_cleared = 0
        new_board = []
        for row in self.board:
            if EMPTY_CELL not in row:
                lines_cleared += 1
            else:
                new_board.append(row)
        
        while len(new_board) < GAME_HEIGHT:
            new_board.insert(0, [EMPTY_CELL for _ in range(GAME_WIDTH)])
        
        self.board = new_board
        self.score += lines_cleared * 100 * (1 + (lines_cleared - 1) * 0.5) # Scoring logic
        if lines_cleared > 0:
            self.master.title(f"Python Tetris - Score: {int(self.score)}")
        self.draw_board()

    def move_piece(self, dx, dy):
        if self.game_over:
            return

        new_x, new_y = self.current_x + dx, self.current_y + dy
        if not self.check_collision(self.current_piece, new_x, new_y):
            self.current_x = new_x
            self.current_y = new_y
            self.draw_board()
            return True
        elif dy == 1: # Tried to move down and collided
            self.merge_piece()
            self.new_piece()
        return False

    def move_left(self, event=None):
        self.move_piece(-1, 0)

    def move_right(self, event=None):
        self.move_piece(1, 0)

    def soft_drop(self, event=None):
        self.move_piece(0, 1)

    def hard_drop(self, event=None):
        if self.game_over:
            return
        while self.move_piece(0, 1):
            pass # Keep dropping until collision
        self.draw_board() # Redraw after dropping and merging

    def rotate_piece(self, event=None):
        if self.game_over:
            return

        rotated_piece = [list(row) for row in zip(*self.current_piece[::-1])]
        
        # Simple wall kick for 1 block - more complex logic for actual tetris
        original_x = self.current_x
        if self.check_collision(rotated_piece, self.current_x, self.current_y):
            # Try moving right
            self.current_x += 1
            if not self.check_collision(rotated_piece, self.current_x, self.current_y):
                self.current_piece = rotated_piece
                self.draw_board()
                return
            # Try moving left
            self.current_x -= 2 # Move back from +1 and then -1 more
            if not self.check_collision(rotated_piece, self.current_x, self.current_y):
                self.current_piece = rotated_piece
                self.draw_board()
                return
            self.current_x = original_x # Reset if no wall kick worked
            return # Still collided
        
        self.current_piece = rotated_piece
        self.draw_board()

    def update_game(self):
        if not self.game_over:
            self.move_piece(0, 1) # Auto drop
            self.master.after(FALL_SPEED, self.update_game)

    def draw_game_over(self):
        self.canvas.create_text(
            GAME_WIDTH * CELL_SIZE / 2, GAME_HEIGHT * CELL_SIZE / 2 - 20,
            text="GAME OVER", fill="white", font=("Helvetica", 24, "bold")
        )
        self.canvas.create_text(
            GAME_WIDTH * CELL_SIZE / 2, GAME_HEIGHT * CELL_SIZE / 2 + 20,
            text=f"Score: {int(self.score)}", fill="white", font=("Helvetica", 18)
        )

if __name__ == "__main__":
    root = tk.Tk()
    game = TetrisGame(root)
    root.mainloop()

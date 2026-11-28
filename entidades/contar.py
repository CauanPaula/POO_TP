from PIL import Image
import os
from collections import deque

# 1. Abre a spritesheet original já com transparência
img = Image.open("./fogo.png").convert("RGBA")
largura, altura = img.size
pixels = img.load()

# 2. Encontra cada chama individual pelo canal alpha (sem cortar ao meio!)
visitado = [[False] * largura for _ in range(altura)]
componentes = []

for y in range(altura):
    for x in range(largura):
        if pixels[x, y][3] > 20 and not visitado[y][x]:
            fila = deque([(x, y)])
            visitado[y][x] = True
            min_x, min_y, max_x, max_y = x, y, x, y
            area = 0

            while fila:
                cx, cy = fila.popleft()
                area += 1
                if cx < min_x: min_x = cx
                if cx > max_x: max_x = cx
                if cy < min_y: min_y = cy
                if cy > max_y: max_y = cy

                # Raio de 10px para juntar as fagulhas soltas à mesma chama
                for dy in range(-10, 11):
                    ny = cy + dy
                    if 0 <= ny < altura:
                        for dx in range(-10, 11):
                            nx = cx + dx
                            if 0 <= nx < largura and not visitado[ny][nx]:
                                if pixels[nx, ny][3] > 20:
                                    visitado[ny][nx] = True
                                    fila.append((nx, ny))

            if area > 100:
                componentes.append((min_x, min_y, max_x + 1, max_y + 1))

# Ordena de cima para baixo e da esquerda para a direita
componentes.sort(key=lambda b: (b[1] // 80, b[0]))

frames = [img.crop(box) for box in componentes]
print(f"Chamas individuais detectadas: {len(frames)}")

# 3. Normaliza todos os frames para 256x256 centralizados
canvas_size = 256
margem = 12
area_maxima = canvas_size - margem * 2

maior_largura = max(f.width for f in frames)
maior_altura = max(f.height for f in frames)
escala = min(area_maxima / maior_largura, area_maxima / maior_altura)

pasta_saida = "imagens/lanca/tiro"
os.makedirs(pasta_saida, exist_ok=True)

# Remove os frames antigos antes de salvar os novos
for antigo in os.listdir(pasta_saida):
    os.remove(os.path.join(pasta_saida, antigo))

for i, frame in enumerate(frames):
    novo_w = int(frame.width * escala)
    novo_h = int(frame.height * escala)
    frame = frame.resize((novo_w, novo_h), Image.Resampling.LANCZOS)

    canvas = Image.new("RGBA", (canvas_size, canvas_size), (0, 0, 0, 0))
    pos_x = (canvas_size - novo_w) // 2
    pos_y = (canvas_size - novo_h) // 2
    canvas.alpha_composite(frame, (pos_x, pos_y))
    canvas.save(f"{pasta_saida}/frame_{i:02d}.png")

print(f"{len(frames)} frames salvos em {pasta_saida}/")
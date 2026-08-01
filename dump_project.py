import os

# Файл, в который запишется весь результат
OUTPUT_FILE = "project_context.txt"

# Расширения файлов, код которых мы хотим скопировать
ALLOWED_EXTENSIONS = {'.java', '.json', '.toml'}

# Папки, которые нужно полностью игнорировать (чтобы не копировать гигабайты мусора)
IGNORE_DIRS = {'.gradle', '.idea', 'build', 'gradle', 'bin', 'generated'}

def generate_structure_and_content():
    with open(OUTPUT_FILE, "w", encoding="utf-8") as out:
        out.write("==================================================\n")
        out.write("СТРУКТУРА ПРОЕКТА (ДЕРЕВО ФАЙЛОВ):\n")
        out.write("==================================================\n\n")
        
        # Сначала генерируем красивое дерево папок и файлов
        for root, dirs, files in os.walk('.'):
            # Фильтруем папки, убирая ненужный мусор
            dirs[:] = [d for d in dirs if d not in IGNORE_DIRS]
            
            level = root.replace('.', '').count(os.sep)
            indent = ' ' * 4 * level
            out.write(f"{indent}[D] {os.path.basename(root)}/\n")
            sub_indent = ' ' * 4 * (level + 1)
            for f in files:
                out.write(f"{sub_indent}[F] {f}\n")
                
        out.write("\n\n==================================================\n")
        out.write("СОДЕРЖИМОЕ ВСЕХ ИСХОДНЫХ ФАЙЛОВ МОДА:\n")
        out.write("==================================================\n\n")
        
        # Теперь проходим по всем файлам и копируем их код
        for root, dirs, files in os.walk('.'):
            dirs[:] = [d for d in dirs if d not in IGNORE_DIRS]
            
            for file in files:
                ext = os.path.splitext(file)[1].lower()
                if ext in ALLOWED_EXTENSIONS:
                    file_path = os.path.join(root, file)
                    
                    out.write(f"\n--- НАЧАЛО ФАЙЛА: {file_path} ---\n")
                    try:
                        with open(file_path, "r", encoding="utf-8") as f_in:
                            out.write(f_in.read())
                    except Exception as e:
                        out.write(f"[Ошибка чтения файла: {e}]\n")
                    out.write(f"\n--- КОНЕЦ ФАЙЛА: {file_path} ---\n")
                    
    print(f" Успешно! Весь проект собран в файл: {OUTPUT_FILE}")

if __name__ == "__main__":
    generate_structure_and_content()
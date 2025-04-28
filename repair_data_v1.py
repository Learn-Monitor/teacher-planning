OLD_TASK_DELIMITER = ","
NEW_TASK_DELIMITER = "¤"

OLD_TITLE_DELIMITER = ":"
NEW_TITLE_DELIMITER = "¶"
print(bytes(NEW_TITLE_DELIMITER, "utf-8").hex())

TASK_TITLE_DELIMITER = "|"
TOPIC_DELIMITER = "\n"

def fix(s: str):
    result = ""
    for i,topic in enumerate(s.split(TOPIC_DELIMITER)):
        if OLD_TITLE_DELIMITER in topic and i != 0:
            title, tasks = topic.split(OLD_TITLE_DELIMITER)
            title = title[::-1].replace(OLD_TASK_DELIMITER, NEW_TASK_DELIMITER, 1)[::-1]
            tasks = TASK_TITLE_DELIMITER.join([t.replace(OLD_TASK_DELIMITER, NEW_TASK_DELIMITER, 1) if i != 0 else t for i, t in enumerate(tasks.split(TASK_TITLE_DELIMITER))])
            result += title + NEW_TITLE_DELIMITER + tasks + TOPIC_DELIMITER
        else:
            result += topic + TOPIC_DELIMITER
    return result

def read_file_completely(file):
    with open(file, encoding="utf-8") as fp:
        return "\n".join([line for line in fp])

def fix_file(inp, outp):
    with open(outp, "w", encoding="utf-8") as file:
        fixed = fix(read_file_completely(inp)).replace("\n\n", "\n")
        file.write(fixed)

if __name__ == "__main__":
    while True:
        inf = input("Kaputte Datei: >>")
        outf = input("Zielpfad: >>")
        fix_file(inf, outf)
        print("Erfolgreich repariert!")
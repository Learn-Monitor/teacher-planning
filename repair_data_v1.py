OLD_TASK_DELIMITER = ","
NEW_TASK_DELIMITER = "¤"

OLD_TITLE_DELIMITER = ":"
NEW_TITLE_DELIMITER = "¶"
print(bytes(NEW_TITLE_DELIMITER, "utf-8").hex())

TASK_TITLE_DELIMITER = "|"
TOPIC_DELIMITER = "\n"

def fix(s: str):
    result = ""
    for topic in s.split(TOPIC_DELIMITER):
        if OLD_TITLE_DELIMITER in topic:
            title, tasks = topic.split(OLD_TITLE_DELIMITER)
            title = title.replace(OLD_TASK_DELIMITER, NEW_TASK_DELIMITER)
            tasks = TASK_TITLE_DELIMITER.join([t.replace(OLD_TASK_DELIMITER, NEW_TASK_DELIMITER, 1) for t in tasks.split(TASK_TITLE_DELIMITER)])
            result += title + NEW_TITLE_DELIMITER + tasks + TOPIC_DELIMITER
        else:
            result += topic + TOPIC_DELIMITER
    return result

def read_file_completely(file):
    with open(file) as fp:
        return "\n".join([line for line in fp])

def fix_file(inp, outp):
    with open(outp, "w") as file:
        fixed = fix(read_file_completely(inp)).replace("\n\n", "\n")
        file.write(fixed)

fix_file("example.lpt", "fixed.lpt")
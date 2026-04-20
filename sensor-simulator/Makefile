CC=gcc
CFLAGS=-Wall -Wextra -O2
LIBS=-lcurl -lm
TARGET=simulator

build: $(TARGET)

$(TARGET): main.c
	$(CC) $(CFLAGS) main.c -o $(TARGET) $(LIBS)

run: $(TARGET)
	./$(TARGET)

clean:
	rm -f $(TARGET)

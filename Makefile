# TicketDesk Makefile
# make        compile everything into bin/
# make run    compile, then start the program
# make test   compile, then run the tests
# make clean  delete compiled files

SRC = src
BIN = bin

all: compile

compile:
	mkdir -p $(BIN)
	javac -d $(BIN) $(SRC)/*.java

run: compile
	java -cp $(BIN) Main

test: compile
	java -cp $(BIN) TicketTest

clean:
	rm -rf $(BIN)

.PHONY: all compile run test clean

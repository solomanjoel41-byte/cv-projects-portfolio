#ifndef SIMPLESHELL_H
#define SIMPLESHELL_H

// Maximum length of input line
#define MAX_LINE 1024

// Funtion prototypes for Stage1 internal commands

// changes the current working directory
void changeDirectory(char **args);

// clears the terminal screen
void clearScreen();

// lists the contents of a directory
void listDirectory(char **args);

// displays the current environment variables
void showEnvironment();

// pauses the shell until the user presses Enter
void pauseShell();

// exits the shell
void quitShell();

// echoes the input arguments back to the user
void echoCommand(char **args);

// displays the help manual
void helpCommand();

void executeExternal(char **args, char **envp);

void handleRedirection(char **args);

int isBackground(char **args);

#endif

// Name: Joel Soloman
// Student ID: 40315
// I acknowlege that this is my own work and have not violated DCU Academic Integrity Policy
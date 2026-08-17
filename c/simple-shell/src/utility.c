#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <libgen.h>
#include "simpleshell.h"

extern char **environ; // Declare the environ variable to access environment variables

// Internal commands

// changes the current working directory
void changeDirectory(char **args) { // If no argument is provided, print the current directory
    if (args[1] == NULL) {
        char cwd[1024];
        getcwd(cwd, sizeof(cwd));
        printf("%s\n", cwd);
    } else { // Attempt to change the directory to the specified path
        if (chdir(args[1]) != 0) { // chdir system call
            perror("chdir"); // Print an error message if the directory change fails
        }
        else{
            // Update the PWD environment variable to reflect the new current working directory
            char cwd[1024];
            getcwd(cwd, sizeof(cwd));
            setenv("PWD", cwd, 1);
        }
    }
}

// clears the terminal screen
void clearScreen() {
    system("clear");
}

void listDirectory(char **args) {
    char command[1024] = "ls -al"; //base command to list directory contents in long format, including hidden files
    if (args[1] != NULL) { // If an argument is provided, append it to the command to specify the directory to list
        strcat(command, " ");
        strcat(command, args[1]);
    }
    system(command); // Execute the command
}

// displays the current environment variables
void showEnvironment() {
    for (int i = 0; environ[i] != NULL; i++) {
        printf("%s\n", environ[i]);
    }
}

// echoes the input arguments back to the user
void echoCommand(char **args) {
    for (int i = 1; args[i] != NULL; i++) {
        printf("%s ", args[i]);
    }
    printf("\n");
}

// displays the help manual
void helpCommand() {
    char *shellPath = getenv("shell"); // Get the path to the shell executable from the environment variable
    if (shellPath == NULL) {
        printf("Shell path not set\n");
        return;
    }

    char pathCopy[1024];
    strcpy(pathCopy, shellPath); // Create a copy of the shell path to manipulate

    char *binDir = dirname(pathCopy); // Get the directory of the shell executable

    char pathCopy2[1024];
    strcpy(pathCopy2, binDir); // Create another copy to manipulate for the readme
    char *rootDir = dirname(pathCopy2); // Get the parent directory of the shell executable

    char fullPath[1100];
    snprintf(fullPath, sizeof(fullPath), "%s/manual/readme.txt", rootDir); // Construct the full path to the readme.txt file

    char command[1200];
    snprintf(command, sizeof(command), "more %s", fullPath); // Construct the command to display the readme.txt file using 'more'
    system(command); // Execute 'more' to display readme.txt
}

// pauses the shell until the user presses Enter
void pauseShell() {
    printf("Press Enter to continue...");
    getchar();
}

// exits the shell
void quitShell() {
    exit(0);
}

// Name: Joel Soloman
// Student ID: 40315
// I acknowlege that this is my own work and have not violated DCU Academic Integrity Policy
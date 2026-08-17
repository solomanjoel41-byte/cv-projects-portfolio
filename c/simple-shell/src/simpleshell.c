#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>

#include <sys/types.h>
#include <sys/wait.h>
#include <fcntl.h>

#include "simpleshell.h"

// Splits input into arguments based on whitespace/tabs/newlines
void parseInput(char *input, char **args) {

    int i = 0;
    args[i] = strtok(input, " \t\n");
    while (args[i] != NULL) {
        i++;
        args[i] = strtok(NULL, " \t\n");
    }
}

// Detects background execution '&' and removes it
int isBackground(char **args) {
    int i = 0;
    while (args[i] != NULL) {
        i++;
    }
    if (i > 0 && strcmp(args[i - 1], "&") == 0) {
        args[i - 1] = NULL; // Remove '&'
        return 1; // Background process
    }
    return 0; // Foreground process
}

// Handles I/O redirection for commands
// Redirection symbols that are supported:
// > overwrites output file
// >> appends to output file
// < reads input from file
// Modifies args to remove redirection symbols
void handleRedirection(char **args) {
    for (int i = 0; args[i] != NULL; i++) {

        // Check for output redirection operator '>'
        if (strcmp(args[i], ">") == 0) {

            // Ensure there is a filename specified after the redirection operator
            if (args[i+1] == NULL){
                printf("No output file specified\n");
                return;
            }

            // Open the file for writing (create if it doesn't exist, truncate if it does)
            int fd = open(args[i+1], O_WRONLY | O_CREAT | O_TRUNC, 0644);

            // Check if the file was opened successfully
            if (fd == -1) {
                perror("open failed");
                return;
            }

            // Redirect stdout to the file
            dup2(fd, STDOUT_FILENO);
            close(fd);

            // Remove the redirection operator and filename from args
            args[i] = NULL;
            args[i+1] = NULL;

            i++; // Skip the filename in the next iteration
        }

        // Check for output redirection operator '>>'
        else if (strcmp(args[i], ">>") == 0) {

            // Ensure there is a filename specified after the redirection operator
            if (args[i+1] == NULL){
                printf("No output file specified\n");
                return;
            }

            // Open the file for writing (create if it doesn't exist, append if it does)
            int fd = open(args[i+1], O_WRONLY | O_CREAT | O_APPEND, 0644);

            // Check if the file was opened successfully
            if (fd == -1) {
                perror("open failed");
                return;
            }

            // Redirect stdout to the file
            dup2(fd, STDOUT_FILENO);
            close(fd);

            // Remove the redirection operator and filename from args
            args[i] = NULL;
            args[i+1] = NULL;

            i++; // Skip the filename in the next iteration
        }

        // Check for input redirection operator '<'
        else if (strcmp(args[i], "<") == 0) {

            // Ensure there is a filename specified after the redirection operator
            if (args[i+1] == NULL){
                printf("No input file specified\n");
                return;
            }

            // Open the file for reading
            int fd = open(args[i+1], O_RDONLY);

            // Check if the file was opened successfully
            if (fd == -1) {
                perror("open failed");
                return;
            }

            // Redirect stdin to the file
            dup2(fd, STDIN_FILENO);
            close(fd);

            // Remove the redirection operator and filename from args
            args[i] = NULL;
            args[i+1] = NULL;

            i++; // Skip the filename in the next iteration
        }
    }
}

void executeExternal(char **args, char **envp) {
    pid_t pid;
    int background = isBackground(args); // Check for background execution and remove '&' if present

    if (args[0] == NULL) {
        return; // No command to execute after handling redirection
    }

    pid = fork(); // Create a child process to execute the external command

    if (pid == 0) {
        // child process

        // Set parent environmental variable
        char *path = getenv("shell");
        if (path != NULL) {
            setenv("parent", path, 1);
        }

        // Execute the command
        execvp(args[0], args);

        // if executing the command fails, print an error message and exit
        perror("Command not found");
        exit(1);

    } else if (pid > 0) {
        // parent process waits
        if (!background) {
            waitpid(pid, NULL, 0); // Wait for foreground process
        }
        else {
            printf("Process running in background with PID: %d\n", pid);
        }
   
    } else {
        perror("fork failed");
    }
}

// Executes the command based on the first argument, handling internal commands and external commands
void executeCommand(char **args, char **envp) {

    if (args[0] == NULL) {
        return; // No command entered
    }

    // Save original stdin and stdout file descriptors to restore after command execution
    int saved_stdin = dup(STDIN_FILENO);
    int saved_stdout = dup(STDOUT_FILENO);

    // Check if dup succeeded
    if (saved_stdin == -1 || saved_stdout == -1) {
        perror("dup failed");
        return;
    }

    handleRedirection(args); // Handle I/O redirection before executing the command

    if (args[0] == NULL) {
        dup2(saved_stdin, STDIN_FILENO);
        dup2(saved_stdout, STDOUT_FILENO);
        close(saved_stdin);
        close(saved_stdout);
        return; // No command to execute after handling redirection
    }

    if (strcmp(args[0], "cd") == 0) {
        changeDirectory(args);
    } else if (strcmp(args[0], "clr") == 0) {
        clearScreen();
    } else if (strcmp(args[0], "dir") == 0) {
        listDirectory(args);
    } else if (strcmp(args[0], "environ") == 0) {
        showEnvironment();
    } else if (strcmp(args[0], "echo") == 0) {
        echoCommand(args);
    } else if (strcmp(args[0], "help") == 0) {
        helpCommand();
    } else if (strcmp(args[0], "pause") == 0) {
        pauseShell();
    } else if (strcmp(args[0], "quit") == 0) {
        quitShell();
    } else {
        // Handle I/O redirection for external commands, error message moved to executeExternal
        executeExternal(args, envp);
    }

    // Restore standard input and output after command execution
    dup2(saved_stdin, STDIN_FILENO);
    dup2(saved_stdout, STDOUT_FILENO);

    close(saved_stdin);
    close(saved_stdout);
}

int main(int argc, char *argv[], char *envp[]) {
    char input[1024];
    char *args[512];
    FILE *inputStream = stdin;

    if (argc > 1) {
        inputStream = fopen(argv[1], "r");
        if (inputStream == NULL) {
            perror("Batch file error");
            exit(1);
        }
    }

    // Set the shell environment variable to full path
    char path[1024];
    if (realpath(argv[0], path) != NULL) {
        setenv("shell", path, 1);
    } else {
        perror("realpath failed");
    }

    //Main shell loop
    while (1) {
        if (inputStream == stdin) {
            char cwd[1024];
            getcwd(cwd, sizeof(cwd));
            printf("%s> ", cwd);
        }

        // Read input from the user or batch file
        if (fgets(input, 1024, inputStream) == NULL) {
            break;
        }

        // Parse the input into arguments and execute the command
        parseInput(input, args);
        executeCommand(args, envp);
    }

    if (inputStream != stdin) {
        fclose(inputStream);
    }

    return 0;
}

// Name: Joel Soloman
// Student ID: 40315
// I acknowlege that this is my own work and have not violated DCU Academic Integrity Policy
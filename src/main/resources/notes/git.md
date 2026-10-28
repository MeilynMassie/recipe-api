# GIT

---

1. TO CREATE SSH KEY FOR GIT
    **NOTE: REMOTE SHOULD SAY <git@github.com>:[USERNAME]/[REPO_NAME].git NOT <https://github.com/[USERNAME]/[REPO_NAME].git>**

   a. `ssh-keygen -t ed25519 -C "<EMAIL>"`

   b. Add ssh key to github

   c. `ssh -T git@github.com`

   d. `git remote set-url origin git@github.com:<USERNAME>/<REPO_NAME>.git`
2. SET USERNAME AND EMAIL GLOBALLY

   a. `git config --global user.name "<USERNAME>"`

   b. `git config --global user.email "<EMAIL>"`
3. VERIFY USERNAME AND EMAIL

   a. `git config user.name`

   b. `git config user.email`
4. TO CHANGE USERNAME AND EMAIL IN COMMIT

    ```
    1. git filter-repo --force \
        --name-callback '
        return b"MeilynMassie"
        ' \
        --email-callback '
        return b"massiemeilyn@gmail.com"
        '

    2. git log --format="%an <%ae>"

    3. git remote add origin https://github.com/MeilynMassie/recipe-api

    4. git fetch origin

    5. git push --force-with-lease origin main

    ```

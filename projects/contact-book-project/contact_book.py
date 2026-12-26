# Contact Book

contacts = {}  # name -> phone number


def add_contact():
    name = input("Name: ").strip().title()
    if name == "":
        print("Name cannot be empty.")
    elif name in contacts:
        print("This contact already exists.")
    else:
        phone = input("Phone: ").strip()
        contacts[name] = phone
        print("Contact added.")


def show_contacts():
    if len(contacts) == 0:
        print("No contacts yet.")
    else:
        for name, phone in contacts.items():
            print(name, "-", phone)


def search_contact():
    name = input("Name to search: ").strip().title()
    if name in contacts:
        print(name, "-", contacts[name])
    else:
        print("Contact not found.")


def edit_contact():
    name = input("Name to edit: ").strip().title()
    if name in contacts:
        contacts[name] = input("New phone: ").strip()
        print("Contact updated.")
    else:
        print("Contact not found.")


def delete_contact():
    name = input("Name to delete: ").strip().title()
    if name in contacts:
        del contacts[name]
        print("Contact deleted.")
    else:
        print("Contact not found.")


while True:
    print("\n--- Contact Book ---")
    print("1. Add contact")
    print("2. Show all contacts")
    print("3. Search")
    print("4. Edit")
    print("5. Delete")
    print("6. Exit")

    choice = input("Choose (1-6): ").strip()

    if choice == "1":
        add_contact()
    elif choice == "2":
        show_contacts()
    elif choice == "3":
        search_contact()
    elif choice == "4":
        edit_contact()
    elif choice == "5":
        delete_contact()
    elif choice == "6":
        print("Goodbye!")
        break
    else:
        print("Invalid choice, try again.")
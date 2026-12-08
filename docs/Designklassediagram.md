```mermaid
classDiagram
    direction TB

    class Main {
        ~main(String[] args)$ void
    }

    class UserInterface {
        -Scanner scanner
        -Controller controller
        +startProgram() void
    }

    class Controller {
        -Chairman chairman
        -Cashier cashier
        -Trainer trainer
        -SwimTeam swimTeam
        -FileHandler fileHandler
        -List~Member~ loadedMembers
        +createMemberWithDisciplines(...) Member
        +getMembers() List~Member~
        +registerPayment(int memberId) boolean
        +getExpectedAnnualIncome() int
        +getPaidIncome() int
        +getUnpaidIncome() int
        +getMembersInArrears() List~Member~
        +registerTrainingResult(...) boolean
        +registerCompetition(...) boolean
        +loadMembers() void
        +saveMembers() void
    }

    class Chairman {
        -List~Member~ listOfMembers
        -int count
        +creatMember(...) Member
        +loadMembers(List~Member~ members) void
    }

    class Cashier {
        +managePayment(Member member) void
        +getMembersInArrears(List~Member~ members) List~Member~
        +calculateExpectedAnnualIncome(List~Member~ members, LocalDate date) int
        +calculatePaidIncome(List~Member~ members, LocalDate date) int
        +calculateUnpaidIncome(List~Member~ members, LocalDate date) int
    }

    class Member {
        -int iD
        -String name
        -LocalDate birthDate
        -String address
        -String email
        -int phone
        -boolean isActive
        -Discipline discipline
        -Set~Discipline~ disciplines
        -int priceForMembership
        -boolean paid
        -ActivityType activityType
        +getAge() int
        +calculateFee(LocalDate date) int
        +registerPayment() void
        +addDiscipline(Discipline discipline) void
    }

    class AthleteMember {
        -int trainingResult
        -LocalDate trainingDate
        -int competitionResult
        -List~Competition~ competitions
        +addCompetition(Competition competition) void
    }

    class Trainer {
        -SwimTeam swimTeam
        +registerTrainingResult(...) boolean
        +registerCompetition(...) boolean
        +getTop5SeniorForDiscipline(Discipline discipline) List~AthleteMember~
        +getTop5JuniorForDiscipline(Discipline discipline) List~AthleteMember~
    }

    class SwimTeam {
        -List~AthleteMember~ seniorTeam
        -List~AthleteMember~ juniorTeam
        +sortMembers(List~Member~ members) void
        +getTop5ForDiscipline(List~AthleteMember~ team, Discipline discipline) List~AthleteMember~
    }

    class Competition {
        -String name
        -LocalDate date
        -Discipline discipline
        -int placement
        -int time
    }

    class FileHandler {
        -String fileName
        -int skippedLineCount
        +saveMembers(List~Member~ members) void
        +loadMembers() List~Member~
    }

    class ActivityType {
        <<enumeration>>
        RECREATIONAL
        COMPETITIVE
    }

    class Discipline {
        <<enumeration>>
        BUTTERFLY
        CRAWL
        BACKSTROKE
        BREASTSTROKE
    }

    Main ..> UserInterface : opretter
    UserInterface --> Controller

    Controller --> Chairman
    Controller --> Cashier
    Controller --> Trainer
    Controller --> SwimTeam
    Controller --> FileHandler
    Controller --> "0..*" Member : loadedMembers

    Chairman --> "0..*" Member : listOfMembers
    Chairman ..> AthleteMember : opretter
    Cashier ..> Member : kontingent og betaling

    Member <|-- AthleteMember
    Member --> "0..*" Discipline
    Member --> "0..1" ActivityType

    Trainer --> SwimTeam
    Trainer ..> AthleteMember : registrerer resultater
    Trainer ..> Competition : opretter

    SwimTeam --> "0..*" AthleteMember : junior og senior
    AthleteMember --> "0..*" Competition

    Competition --> "1" Discipline

    FileHandler ..> Member : gemmer og indlæser
    FileHandler ..> AthleteMember : gemmer og indlæser
```